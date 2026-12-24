package com.eventosfisi.speaker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@IntegrationTest
class SpeakerFileTest {

    private static final Path UPLOADS = Path.of(IntegrationTest.UPLOAD_DIR);
    private static final byte[] PDF = "%PDF-1.7 test".getBytes(StandardCharsets.US_ASCII);
    private static final int LIMIT = 512 * 1024;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void startWithOneSpeakerAndNoFiles() throws IOException {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Ana', '{noop}test', DATE '1980-05-09', 'F')
                """).update();
        for (var file : storedFiles()) {
            Files.delete(file);
        }
    }

    @Test
    void savesTheFileAndShowsItsName() throws Exception {
        upload("Resumen de ponencia.pdf", PDF).andExpect(status().isNoContent());

        assertThat(storedFiles()).singleElement().satisfies(file -> assertThat(file).hasBinaryContent(PDF));
        mvc.perform(get("/api/speakers/me").with(speaker()))
                .andExpect(jsonPath("$.fileName").value("Resumen de ponencia.pdf"));
    }

    /** S1: anyone could upload. */
    @Test
    void anonymousUploadsAreRejected() throws Exception {
        mvc.perform(multipart(HttpMethod.PUT, "/api/speakers/me/file")
                        .file(new MockMultipartFile("file", "a.pdf", null, PDF)).with(csrf()))
                .andExpect(status().isUnauthorized());

        assertThat(storedFiles()).isEmpty();
    }

    /** S1: the name could point outside the folder. As in 2006, only its last part counts. */
    @ParameterizedTest
    @CsvSource({"../escape.pdf", "/etc/escape.pdf", "C:\\temp\\escape.pdf", "..\\escape.pdf"})
    void pathsInTheNameAreIgnored(String name) throws Exception {
        upload(name, PDF).andExpect(status().isNoContent());

        assertThat(storedFiles()).hasSize(1);
        assertThat(UPLOADS.resolveSibling("escape.pdf")).doesNotExist();
        assertThat(jdbc.sql("SELECT file_name FROM speaker").query(String.class).single()).isEqualTo("escape.pdf");
    }

    @ParameterizedTest
    @CsvSource({
            "a.pdf, 255044462D", "A.PDF, 255044462D",
            "a.doc, D0CF11E0A1B11AE1", "a.ppt, D0CF11E0A1B11AE1",
            "a.docx, 504B0304", "a.pptx, 504B0304"})
    void acceptsPdfWordAndPowerPoint(String name, String firstBytes) throws Exception {
        upload(name, HexFormat.of().parseHex(firstBytes)).andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @CsvSource({
            "a.jsp, 255044462D", "a.html, 3C68746D6C", "a, 255044462D", "a.pdf.exe, 255044462D", "pdf, 255044462D",
            "a.pdf, 4D5A9000", "a.docx, D0CF11E0A1B11AE1", "a.pdf, 2550", "a.pdf, ''", "'', 255044462D"})
    void rejectsOtherTypesAndDisguisedFiles(String name, String firstBytes) throws Exception {
        upload(name, HexFormat.of().parseHex(firstBytes))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());

        assertThat(storedFiles()).isEmpty();
    }

    @Test
    void acceptsUpTo512Kilobytes() throws Exception {
        upload("a.pdf", Arrays.copyOf(PDF, LIMIT + 1)).andExpect(status().isBadRequest());
        upload("a.pdf", Arrays.copyOf(PDF, LIMIT)).andExpect(status().isNoContent());
    }

    @Test
    void rejectsNamesThatDoNotFit() throws Exception {
        upload("x".repeat(247) + ".pdf", PDF).andExpect(status().isBadRequest());
        upload("x".repeat(246) + ".pdf", PDF).andExpect(status().isNoContent());
    }

    @Test
    void aNewFileReplacesThePreviousOne() throws Exception {
        upload("first.pdf", PDF);
        upload("second.docx", HexFormat.of().parseHex("504B0304")).andExpect(status().isNoContent());

        assertThat(storedFiles()).singleElement().satisfies(file -> assertThat(file.toString()).endsWith(".docx"));
    }

    /** Two speakers uploading the same file name used to overwrite each other. */
    @Test
    void speakersDoNotOverwriteEachOther() throws Exception {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakerb', '00000002', 'Luis', '{noop}test', DATE '1980-05-09', 'M')
                """).update();

        upload("resumen.pdf", PDF);
        upload("resumen.pdf", PDF, user("speakerb").roles("SPEAKER"));

        assertThat(storedFiles()).hasSize(2);
    }

    @Test
    void keepsNoFileWhenTheDatabaseFails() throws IOException {
        jdbc.sql("ALTER TABLE speaker RENAME TO unavailable").update();

        assertThatThrownBy(() -> upload("a.pdf", PDF)).isNotNull();

        assertThat(storedFiles()).isEmpty();
    }

    @Test
    void missingFileIsRejected() throws Exception {
        mvc.perform(multipart(HttpMethod.PUT, "/api/speakers/me/file").with(speaker()).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    private ResultActions upload(String name, byte[] content) throws Exception {
        return upload(name, content, speaker());
    }

    private ResultActions upload(String name, byte[] content, RequestPostProcessor speaker) throws Exception {
        return mvc.perform(multipart(HttpMethod.PUT, "/api/speakers/me/file")
                .file(new MockMultipartFile("file", name, "application/octet-stream", content))
                .with(speaker).with(csrf()));
    }

    private static RequestPostProcessor speaker() {
        return user("speakera").roles("SPEAKER");
    }

    private static List<Path> storedFiles() throws IOException {
        if (Files.notExists(UPLOADS)) {
            return List.of();
        }
        try (var files = Files.list(UPLOADS)) {
            return files.toList();
        }
    }
}
