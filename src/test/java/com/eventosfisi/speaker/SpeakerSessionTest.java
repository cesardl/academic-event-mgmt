package com.eventosfisi.speaker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class SpeakerSessionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    /** A speaker imported from the legacy database, with a plain-text password. */
    @BeforeEach
    void insertImportedSpeaker() {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, paternal_surname, encoded_password, birth_date, sex)
                VALUES ('AbCdEfGh', '00000001', 'Ana', 'Quispe', '{noop}Secreto1', DATE '1980-05-09', 'F')
                """).update();
    }

    @Test
    void signedInSpeakerSeesTheirProfile() throws Exception {
        var session = sessionOf(logIn("AbCdEfGh", "Secreto1").andExpect(status().isNoContent()));

        mvc.perform(get("/api/speakers/me").session(session))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code": "AbCdEfGh", "firstNames": "Ana", "paternalSurname": "Quispe"}
                        """));
    }

    @Test
    void codeIgnoresCase() throws Exception {
        logIn("abcdefgh", "Secreto1").andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @CsvSource({"AbCdEfGh, secreto1", "AbCdEfGh, ''", "unknown, Secreto1"})
    void wrongCredentialsAreRejected(String code, String password) throws Exception {
        logIn(code, password).andExpect(status().isUnauthorized());
    }

    @Test
    void importedPasswordIsHashedOnFirstLogin() throws Exception {
        logIn("AbCdEfGh", "Secreto1").andExpect(status().isNoContent());

        var stored = jdbc.sql("SELECT encoded_password FROM speaker").query(String.class).single();

        assertThat(stored).startsWith("{bcrypt}");
        logIn("AbCdEfGh", "Secreto1").andExpect(status().isNoContent());
    }

    @Test
    void profileNeedsASession() throws Exception {
        mvc.perform(get("/api/speakers/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        var session = sessionOf(logIn("AbCdEfGh", "Secreto1"));

        mvc.perform(post("/api/logout").with(csrf()).session(session)).andExpect(status().isNoContent());

        assertThat(session.isInvalid()).isTrue();
    }

    /** R6: used to answer with a 500 page. */
    @Test
    void logoutWithoutASessionIsHarmless() throws Exception {
        mvc.perform(post("/api/logout").with(csrf())).andExpect(status().isNoContent());
    }

    /** R7: a database failure used to look like a wrong password. */
    @Test
    void databaseFailureIsNotReportedAsWrongCredentials() {
        jdbc.sql("ALTER TABLE speaker RENAME TO unavailable").update();

        assertThatThrownBy(() -> logIn("AbCdEfGh", "Secreto1"))
                .isInstanceOf(AuthenticationServiceException.class);
    }

    private ResultActions logIn(String code, String password) throws Exception {
        return mvc.perform(post("/api/speakers/login").with(csrf())
                .param("username", code).param("password", password));
    }

    private static MockHttpSession sessionOf(ResultActions login) {
        return (MockHttpSession) login.andReturn().getRequest().getSession(false);
    }
}
