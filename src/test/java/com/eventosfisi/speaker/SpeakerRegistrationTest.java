package com.eventosfisi.speaker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import com.jayway.jsonpath.JsonPath;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class SpeakerRegistrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private JsonMapper json;

    @Test
    void givesACodeMadeOfLettersOfTheNameAndAPasswordThatWorks() throws Exception {
        var body = register(Map.of("firstNames", "José María"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String code = JsonPath.read(body, "$.code");
        String password = JsonPath.read(body, "$.password");

        assertThat(code).matches("[JoséMaría]{8}");
        assertThat(password).hasSize(8);
        logIn(code, password).andExpect(status().isNoContent());
    }

    /** S4. */
    @Test
    void storesThePasswordHashed() throws Exception {
        register(Map.of()).andExpect(status().isCreated());

        var stored = jdbc.sql("SELECT encoded_password FROM speaker").query(String.class).single();

        assertThat(stored).startsWith("{bcrypt}");
    }

    /** S3. */
    @Test
    void neverLogsThePassword(CapturedOutput output) throws Exception {
        var body = register(Map.of()).andReturn().getResponse().getContentAsString();
        String password = JsonPath.read(body, "$.password");
        logIn(JsonPath.read(body, "$.code"), password).andExpect(status().isNoContent());

        assertThat(output.getAll()).doesNotContain(password);
    }

    /** R4: a blank name used to loop forever, and an empty surname used to crash. */
    @ParameterizedTest
    @CsvSource({
            "nationalId, ' '", "nationalId, ''", "nationalId, 123456789",
            "firstNames, '   '", "firstNames, 123", "firstNames,",
            "paternalSurname, ''",
            "sex, X", "birthDate, 2999-01-01", "birthDate,", "email, not-an-email"})
    void rejectsInvalidFieldsByName(String field, String value) throws Exception {
        register(mapOfNullable(field, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).isNotEmpty());
    }

    /** R6: used to answer with a 500 page. */
    @Test
    void rejectsDatesThatDoNotExist() throws Exception {
        register(Map.of("birthDate", "2000-02-30")).andExpect(status().isBadRequest());
    }

    @Test
    void acceptsAnAddressOfSixtyCharactersButNotMore() throws Exception {
        register(Map.of("address", "x".repeat(61))).andExpect(jsonPath("$.errors.address").isNotEmpty());
        register(Map.of("address", "x".repeat(60))).andExpect(status().isCreated());
    }

    /** Only one code can be made from this name, ignoring case. */
    @Test
    void findsAnotherCodeWhenTheNameHasNoneLeft() throws Exception {
        register(Map.of("firstNames", "Aa", "nationalId", "00000001")).andExpect(status().isCreated());
        register(Map.of("firstNames", "Aa", "nationalId", "00000002")).andExpect(status().isCreated());
    }

    @Test
    void rejectsANationalIdAlreadyRegistered() throws Exception {
        register(Map.of()).andExpect(status().isCreated());

        register(Map.of())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un ponente con ese DNI."));
    }

    private ResultActions register(Map<String, String> changes) throws Exception {
        var speaker = new HashMap<>(Map.of(
                "nationalId", "12345678", "firstNames", "Ana", "paternalSurname", "Quispe",
                "birthDate", "1980-05-09", "sex", "F"));
        speaker.putAll(changes);
        return mvc.perform(post("/api/speakers").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(speaker)));
    }

    private ResultActions logIn(String code, String password) throws Exception {
        return mvc.perform(post("/api/speakers/login").with(csrf())
                .param("username", code).param("password", password));
    }

    private static Map<String, String> mapOfNullable(String key, String value) {
        var map = new HashMap<String, String>();
        map.put(key, value);
        return map;
    }
}
