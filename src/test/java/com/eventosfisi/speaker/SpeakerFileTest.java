package com.eventosfisi.speaker;

import static com.eventosfisi.Csrf.csrf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.containers.GenericContainer;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class SpeakerFileTest {

    private static final String FOLDER = "/home/" + IntegrationTest.SFTP_USER + "/files";
    private static final byte[] PDF = "%PDF-1.7 test".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] DOCX = HexFormat.of().parseHex("504B0304");
    private static final int LIMIT = 512 * 1024;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private GenericContainer<?> sftp;

    @BeforeEach
    void startWithOneSpeakerAndNoFiles() throws Exception {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Ana', '{noop}test', DATE '1980-05-09', 'F')
                """).update();
        onServer("rm -f " + FOLDER + "/*");
    }

    @Test
    void savesTheFileAndShowsItsName() throws Exception {
        upload("Resumen de ponencia.pdf", PDF).andExpect(status().isNoContent());

        assertThat(storedFiles()).singleElement().asString().matches("[0-9a-f-]{36}\\.pdf");
        mvc.perform(get("/api/speakers/me").with(speaker()))
                .andExpect(jsonPath("$.fileName").value("Resumen de ponencia.pdf"));
    }

    @Test
    void downloadsTheFileWithItsOriginalName() throws Exception {
        var everyByte = Arrays.copyOf(PDF, LIMIT);
        for (int i = PDF.length; i < LIMIT; i++) {
            everyByte[i] = (byte) i;
        }
        upload("Diseño \"final\".pdf", everyByte).andExpect(status().isNoContent());

        download(speaker())
                .andExpect(status().isOk())
                .andExpect(content().bytes(everyByte))
                .andExpect(content().contentType("application/octet-stream"))
                .andExpect(header().string("Content-Disposition", allOf(
                        startsWith("attachment;"), containsString("filename*=UTF-8''Dise%C3%B1o%20%22final%22.pdf"))))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void thereIsNothingToDownloadBeforeTheFirstUpload() throws Exception {
        download(speaker()).andExpect(status().isNotFound());
    }

    @Test
    void aFileMissingFromTheServerIsNotFound() throws Exception {
        upload("a.pdf", PDF).andExpect(status().isNoContent());
        onServer("rm " + FOLDER + "/*");

        download(speaker()).andExpect(status().isNotFound());
    }

    /** S1: anyone could upload. */
    @Test
    void onlySpeakersReachFiles() throws Exception {
        mvc.perform(multipart(HttpMethod.PUT, "/api/speakers/me/file")
                        .file(new MockMultipartFile("file", "a.pdf", null, PDF)).with(csrf()))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/speakers/me/file")).andExpect(status().isUnauthorized());

        var attendee = user("12").roles("ATTENDEE");
        upload("a.pdf", PDF, attendee).andExpect(status().isForbidden());
        download(attendee).andExpect(status().isForbidden());

        assertThat(storedFiles()).isEmpty();
    }

    /** S1: the name could point outside the folder. As in 2006, only its last part counts. */
    @ParameterizedTest
    @CsvSource({"../escape.pdf", "/etc/escape.pdf", "C:\\temp\\escape.pdf", "..\\escape.pdf"})
    void pathsInTheNameAreIgnored(String name) throws Exception {
        upload(name, PDF).andExpect(status().isNoContent());

        assertThat(storedFiles()).singleElement().asString().doesNotContain("escape");
        assertThat(onServer("find / -name '*escape*' -not -path '/proc/*' -not -path '/sys/*'")).isEmpty();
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
        upload("second.docx", DOCX).andExpect(status().isNoContent());

        assertThat(storedFiles()).singleElement().asString().endsWith(".docx");
        download(speaker()).andExpect(content().bytes(DOCX));
    }

    /** Two speakers uploading the same file name used to overwrite each other. */
    @Test
    void speakersDoNotOverwriteEachOther() throws Exception {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakerb', '00000002', 'Luis', '{noop}test', DATE '1980-05-09', 'M')
                """).update();

        var other = user("speakerb").roles("SPEAKER");
        var otherContent = "%PDF-1.7 other".getBytes(StandardCharsets.US_ASCII);

        upload("resumen.pdf", PDF);
        upload("resumen.pdf", otherContent, other);

        download(speaker()).andExpect(content().bytes(PDF));
        download(other).andExpect(content().bytes(otherContent));
    }

    @Test
    void aFailingServerIsAControlledError(CapturedOutput log) throws Exception {
        upload("a.pdf", PDF).andExpect(status().isNoContent());
        onServer("usermod -p '*' " + IntegrationTest.SFTP_USER);
        try {
            upload("b.pdf", PDF).andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.detail").value("El servicio de archivos no está disponible."));
            download(speaker()).andExpect(status().isServiceUnavailable());
        } finally {
            onServer("echo '" + IntegrationTest.SFTP_USER + ":" + IntegrationTest.SFTP_PASSWORD + "' | chpasswd");
        }

        mvc.perform(get("/api/speakers/me").with(speaker())).andExpect(jsonPath("$.fileName").value("a.pdf"));
        download(speaker()).andExpect(content().bytes(PDF));
        assertThat(log).contains("FileStorageException").doesNotContain(IntegrationTest.SFTP_PASSWORD);
    }

    @Test
    void keepsNoFileWhenTheDatabaseFails() throws Exception {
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

    private ResultActions download(RequestPostProcessor speaker) throws Exception {
        return mvc.perform(get("/api/speakers/me/file").with(speaker));
    }

    private static RequestPostProcessor speaker() {
        return user("speakera").roles("SPEAKER");
    }

    private List<String> storedFiles() throws Exception {
        return onServer("ls " + FOLDER).lines().toList();
    }

    private String onServer(String command) throws Exception {
        var result = sftp.execInContainer("sh", "-c", command);
        assertThat(result.getExitCode()).as(result.getStderr()).isZero();
        return result.getStdout();
    }
}
