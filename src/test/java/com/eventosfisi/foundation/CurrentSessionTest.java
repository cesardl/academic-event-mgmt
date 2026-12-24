package com.eventosfisi.foundation;

import static com.eventosfisi.Csrf.csrf;
import static org.assertj.core.api.Assertions.assertThat;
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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/** Every tab of a browser sends the same session, so here a session stands for a browser. */
@IntegrationTest
class CurrentSessionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void insertOneAttendeeAndOneSpeaker() {
        jdbc.sql("""
                INSERT INTO attendee (code, national_id, encoded_password, birth_date, attendee_type_id)
                VALUES (12, '00000001', '{noop}Secreto1', DATE '2000-01-31', 1)
                """).update();
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Luis', '{noop}Secreto1', DATE '1980-05-09', 'M')
                """).update();
    }

    @Test
    void anonymousVisitorsHaveNoRoleAndOpenNoSession() throws Exception {
        var request = mvc.perform(get("/api/session"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"role\": null}", JsonCompareMode.STRICT))
                .andReturn().getRequest();

        assertThat(request.getSession(false)).isNull();
    }

    @ParameterizedTest
    @CsvSource({"/api/speakers, speakera, SPEAKER", "/api/attendees, 12, ATTENDEE"})
    void tellsTheRoleUntilTheUserLogsOut(String accounts, String code, String role) throws Exception {
        var browser = logIn(accounts, code);
        expectRole(browser, "\"" + role + "\"");

        logOut(browser);

        expectRole(new MockHttpSession(), "null");
    }

    @ParameterizedTest
    @CsvSource({"/api/speakers, speakera", "/api/attendees, 12"})
    void anAccountCanBeOpenInTwoBrowsers(String accounts, String code) throws Exception {
        var first = logIn(accounts, code);
        var second = logIn(accounts, code);

        logOut(first);

        assertThat(first.isInvalid()).isTrue();
        mvc.perform(get(accounts + "/me").session(second)).andExpect(status().isOk());
    }

    private void expectRole(MockHttpSession browser, String role) throws Exception {
        mvc.perform(get("/api/session").session(browser))
                .andExpect(content().json("{\"role\": " + role + "}", JsonCompareMode.STRICT));
    }

    private MockHttpSession logIn(String accounts, String code) throws Exception {
        var login = mvc.perform(post(accounts + "/login").with(csrf())
                .param("username", code).param("password", "Secreto1"));
        login.andExpect(status().isNoContent());
        return (MockHttpSession) login.andReturn().getRequest().getSession(false);
    }

    private void logOut(MockHttpSession browser) throws Exception {
        mvc.perform(post("/api/logout").with(csrf()).session(browser)).andExpect(status().isNoContent());
    }
}
