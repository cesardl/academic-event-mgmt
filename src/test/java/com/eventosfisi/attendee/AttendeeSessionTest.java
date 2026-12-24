package com.eventosfisi.attendee;

import static com.eventosfisi.Csrf.csrf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@IntegrationTest
class AttendeeSessionTest {

    private static final String ATTENDEES = "/api/attendees";
    private static final String SPEAKERS = "/api/speakers";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    /** Imported accounts, with plain-text passwords. */
    @BeforeEach
    void insertOneAttendeeAndOneSpeaker() {
        jdbc.sql("""
                INSERT INTO attendee (code, national_id, first_names, paternal_surname, encoded_password, birth_date,
                    attendee_type_id)
                VALUES (12, '00000001', 'Ana', 'Quispe', '{noop}Secreto1', DATE '2000-01-31', 1)
                """).update();
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Luis', '{noop}Secreto2', DATE '1980-05-09', 'M')
                """).update();
    }

    @Test
    void signedInAttendeeSeesTheirProfile() throws Exception {
        var session = sessionOf(logIn(ATTENDEES, "12", "Secreto1").andExpect(status().isNoContent()));

        mvc.perform(get("/api/attendees/me").session(session))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"code": 12, "firstNames": "Ana", "paternalSurname": "Quispe"}
                        """));
    }

    @ParameterizedTest
    @CsvSource({"12, secreto1", "12, ''", "13, Secreto1", "abc, Secreto1", "'', Secreto1", "-12, Secreto1",
            "99999999999999, Secreto1"})
    void wrongCredentialsAreRejected(String code, String password) throws Exception {
        logIn(ATTENDEES, code, password).andExpect(status().isUnauthorized());
    }

    @Test
    void importedPasswordIsHashedOnFirstLogin() throws Exception {
        logIn(ATTENDEES, "12", "Secreto1").andExpect(status().isNoContent());

        assertThat(jdbc.sql("SELECT encoded_password FROM attendee").query(String.class).single())
                .startsWith("{bcrypt}");
        logIn(ATTENDEES, "12", "Secreto1").andExpect(status().isNoContent());
    }

    /** The code still identifies the attendee afterwards. */
    @ParameterizedTest
    @CsvSource({"AQuispe", "aquispe"})
    void anAttendeeWithAUsernameCanLogInWithIt(String username) throws Exception {
        jdbc.sql("UPDATE attendee SET username = 'AQuispe'").update();

        var session = sessionOf(logIn(ATTENDEES, username, "Secreto1").andExpect(status().isNoContent()));

        mvc.perform(get("/api/attendees/me").session(session)).andExpect(jsonPath("$.code").value(12));
        logIn(ATTENDEES, "12", "Secreto1").andExpect(status().isNoContent());
        logIn(ATTENDEES, username, "secreto1").andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @CsvSource({"13", "''"})
    void aUsernameCannotLookLikeACode(String username) {
        var update = jdbc.sql("UPDATE attendee SET username = ?").param(username);

        assertThatThrownBy(update::update)
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void accountsOnlyWorkInTheirOwnLogin() throws Exception {
        logIn(SPEAKERS, "12", "Secreto1").andExpect(status().isUnauthorized());
        logIn(ATTENDEES, "speakera", "Secreto2").andExpect(status().isUnauthorized());
    }

    @Test
    void eachRoleOnlyReachesItsOwnPaths() throws Exception {
        var attendee = sessionOf(logIn(ATTENDEES, "12", "Secreto1"));
        var speaker = sessionOf(logIn(SPEAKERS, "speakera", "Secreto2"));

        mvc.perform(get("/api/speakers/me").session(attendee)).andExpect(status().isForbidden());
        mvc.perform(get("/api/attendees/me").session(speaker)).andExpect(status().isForbidden());
        mvc.perform(get("/api/attendees/me")).andExpect(status().isUnauthorized());
    }

    /** The second account used to replace the first without a warning. */
    @ParameterizedTest
    @CsvSource({
            "/api/speakers,  speakera, Secreto2, /api/attendees, 12,       Secreto1",
            "/api/attendees, 12,       Secreto1, /api/speakers,  speakera, Secreto2",
            "/api/speakers,  speakera, Secreto2, /api/speakers,  speakera, Secreto2",
            "/api/attendees, 12,       Secreto1, /api/attendees, 12,       wrong"})
    void loginIsRefusedUntilTheCurrentSessionEnds(String accounts, String code, String password,
            String nextAccounts, String nextCode, String nextPassword) throws Exception {
        var session = sessionOf(logIn(accounts, code, password));

        mvc.perform(login(nextAccounts, nextCode, nextPassword).session(session)).andExpect(status().isConflict());

        mvc.perform(get(accounts + "/me").session(session)).andExpect(status().isOk());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        var session = sessionOf(logIn(ATTENDEES, "12", "Secreto1"));

        mvc.perform(post("/api/logout").with(csrf()).session(session)).andExpect(status().isNoContent());

        assertThat(session.isInvalid()).isTrue();
    }

    private ResultActions logIn(String accounts, String code, String password) throws Exception {
        return mvc.perform(login(accounts, code, password));
    }

    private static MockHttpServletRequestBuilder login(String accounts, String code, String password) {
        return post(accounts + "/login").with(csrf()).param("username", code).param("password", password);
    }

    private static MockHttpSession sessionOf(ResultActions login) {
        return (MockHttpSession) login.andReturn().getRequest().getSession(false);
    }
}
