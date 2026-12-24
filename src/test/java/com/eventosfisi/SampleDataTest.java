package com.eventosfisi;

import static com.eventosfisi.Csrf.csrf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Fails when a migration makes db/sample-data.sql out of date. */
@IntegrationTest
class SampleDataTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void loadTheSampleData() {
        jdbc.execute((Connection connection) -> {
            ScriptUtils.executeSqlScript(connection, new FileSystemResource("db/sample-data.sql"));
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({
            "/api/speakers, arojas01, ejemplo123", "/api/speakers, lsoto002, ejemplo123",
            "/api/speakers, mdiaz003, ejemplo123", "/api/speakers, asCaaaar, aaiaaaDz",
            "/api/attendees, 1, ejemplo123", "/api/attendees, 2, ejemplo123", "/api/attendees, 3, ejemplo123",
            "/api/attendees, ECordova, edgar", "/api/attendees, DMartinez, delia", "/api/attendees, LHanampa, luis"})
    void everyAccountCanLogIn(String accounts, String code, String password) throws Exception {
        mvc.perform(post(accounts + "/login").with(csrf()).param("username", code).param("password", password))
                .andExpect(status().isNoContent());
    }

    @Test
    void storesNoPlainTextPassword() {
        assertThat(jdbc.queryForList("""
                SELECT encoded_password FROM speaker UNION ALL SELECT encoded_password FROM attendee
                """, String.class)).hasSize(10).allMatch(password -> password.startsWith("{bcrypt}"));
    }

    @Test
    void theLandingPageHasEvents() throws Exception {
        mvc.perform(get("/api/conferences/upcoming"))
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].title").value("Introducción a la inteligencia artificial"));
    }

    /** The second time, the events move to their dates again and nothing else changes. */
    @Test
    void canBeLoadedAgain() {
        var before = contents();
        jdbc.update("UPDATE scheduled_conference SET event_date = DATE '2006-11-20'");

        loadTheSampleData();

        assertThat(contents()).isEqualTo(before);
    }

    /** Codes that other people already have are not taken from them. */
    @Test
    void attendeesGetTheNextFreeCodes() {
        jdbc.update("DELETE FROM attendee WHERE username IS NOT NULL");
        jdbc.update("""
                INSERT INTO attendee (code, national_id, encoded_password, birth_date, attendee_type_id)
                VALUES (4, 'registered', '{noop}test', DATE '2000-01-31', 1)
                """);

        loadTheSampleData();

        assertThat(jdbc.queryForList("SELECT code FROM attendee WHERE username IS NOT NULL ORDER BY code",
                Integer.class)).containsExactly(5, 6, 7);
    }

    private String contents() {
        return jdbc.queryForObject("""
                SELECT concat_ws(' ',
                    (SELECT string_agg(s::text, ' ' ORDER BY s.code) FROM speaker s),
                    (SELECT string_agg(a::text, ' ' ORDER BY a.code) FROM attendee a),
                    (SELECT string_agg(r::text, ' ' ORDER BY r.id) FROM room r),
                    (SELECT string_agg(c::text, ' ' ORDER BY c.id) FROM scheduled_conference c))
                """, String.class);
    }
}
