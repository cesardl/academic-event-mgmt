package com.eventosfisi.conference;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class UpcomingEventsTest {

    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("America/Lima"));

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void insertOneRoomAndOneSpeaker() {
        jdbc.sql("INSERT INTO room (id, location) VALUES (101, 'Auditorio')").update();
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Ana', '{noop}test', DATE '1980-05-09', 'F')
                """).update();
    }

    @Test
    void anyoneSeesTheEventsFromTodayOnByDateAndTime() throws Exception {
        insert("Later", TODAY.plusYears(1), "09:00");
        insert("Today, afternoon", TODAY, "15:00");
        insert("Yesterday", TODAY.minusDays(1), "09:00");
        insert("Today, morning", TODAY, "09:00");
        insert("Without a date", null, "09:00");

        list().andExpect(content().json("""
                [{"title": "Today, morning", "description": "About it", "date": "%1$s",
                  "startTime": "09:00", "endTime": "18:00", "location": "Auditorio"},
                 {"title": "Today, afternoon", "description": "About it", "date": "%1$s",
                  "startTime": "15:00", "endTime": "18:00", "location": "Auditorio"},
                 {"title": "Later", "description": "About it", "date": "%2$s",
                  "startTime": "09:00", "endTime": "18:00", "location": "Auditorio"}]
                """.formatted(TODAY, TODAY.plusYears(1)), JsonCompareMode.STRICT));
    }

    @Test
    void isEmptyWithoutEvents() throws Exception {
        list().andExpect(content().json("[]", JsonCompareMode.STRICT));
    }

    @Test
    void anEventWithADateNeedsATitle() {
        assertThatThrownBy(() -> insert(null, TODAY, "09:00")).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void theImageOfTheCardsIsPublic() throws Exception {
        mvc.perform(get("/img/event-placeholder.svg"))
                .andExpect(status().isOk()).andExpect(content().contentType("image/svg+xml"));
    }

    private ResultActions list() throws Exception {
        return mvc.perform(get("/api/conferences/upcoming")).andExpect(status().isOk());
    }

    private void insert(String title, LocalDate date, String startTime) {
        jdbc.sql("""
                INSERT INTO scheduled_conference (title, description, event_date, start_time, end_time,
                    speaker_code, room_id)
                VALUES (?, 'About it', ?, ?, '18:00', 'speakera', 101)
                """).params(title, date, startTime).update();
    }
}
