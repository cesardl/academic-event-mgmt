package com.eventosfisi.conference;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class ConferenceListTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @Test
    void listsConferencesWithTheirRoomAndSpeakerByDateAndThoseWithoutOneLast() throws Exception {
        jdbc.sql("""
                INSERT INTO room (id, location) VALUES (101, 'Auditorio'), (102, 'Aula 1'), (103, 'Unused')
                """).update();
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, paternal_surname, maternal_surname,
                    encoded_password, birth_date, sex)
                VALUES ('speakera', '00000001', 'Ana', 'Quispe', 'Rojas', '{noop}test', DATE '1980-05-09', 'F'),
                       ('speakerb', '00000002', 'Luis', 'Soto', NULL, '{noop}test', DATE '1980-05-09', 'M')
                """).update();
        jdbc.sql("""
                INSERT INTO scheduled_conference (id, title, event_date, start_time, end_time, day, speaker_code,
                    room_id)
                VALUES (202, NULL, NULL, '10:00', '11:00', 'Martes', 'speakerb', 101),
                       (204, 'Pruebas', DATE '2006-11-20', '09:00', '10:00', NULL, 'speakera', 102),
                       (203, NULL, NULL, NULL, NULL, NULL, 'speakera', 101)
                """).update();

        list("ATTENDEE").andExpect(status().isOk()).andExpect(content().json("""
                [{"title": "Pruebas", "location": "Aula 1", "speaker": "Ana Quispe Rojas",
                  "date": "2006-11-20", "day": null, "startTime": "09:00", "endTime": "10:00"},
                 {"title": null, "location": "Auditorio", "speaker": "Luis Soto",
                  "date": null, "day": "Martes", "startTime": "10:00", "endTime": "11:00"},
                 {"title": null, "location": "Auditorio", "speaker": "Ana Quispe Rojas",
                  "date": null, "day": null, "startTime": null, "endTime": null}]
                """, JsonCompareMode.STRICT));
    }

    @Test
    void isEmptyWithoutConferences() throws Exception {
        list("ATTENDEE").andExpect(status().isOk()).andExpect(content().json("[]", JsonCompareMode.STRICT));
    }

    @Test
    void onlyAttendeesSeeTheList() throws Exception {
        mvc.perform(get("/api/conferences")).andExpect(status().isUnauthorized());
        list("SPEAKER").andExpect(status().isForbidden());
    }

    private ResultActions list(String role) throws Exception {
        return mvc.perform(get("/api/conferences").with(user("someone").roles(role)));
    }
}
