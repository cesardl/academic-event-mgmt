package com.eventosfisi;

import static com.eventosfisi.Csrf.csrf;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/** Fails when a migration makes db/sample-data.sql out of date. */
@IntegrationTest
class SampleDataTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void sampleAccountsWorkAndEventsAreListed() throws Exception {
        jdbc.execute((Connection connection) -> {
            ScriptUtils.executeSqlScript(connection, new FileSystemResource("db/sample-data.sql"));
            return null;
        });

        logIn("/api/speakers", "arojas01");
        var attendee = logIn("/api/attendees", "1");
        mvc.perform(get("/api/conferences").session(attendee))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[1].speaker").value("Ana Rojas Núñez"));
        mvc.perform(get("/api/conferences/upcoming"))
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].title").value("Introducción a la inteligencia artificial"));
    }

    private MockHttpSession logIn(String accounts, String code) throws Exception {
        var login = mvc.perform(post(accounts + "/login").with(csrf())
                .param("username", code).param("password", "ejemplo123"));
        login.andExpect(status().isNoContent());
        return (MockHttpSession) login.andReturn().getRequest().getSession(false);
    }
}
