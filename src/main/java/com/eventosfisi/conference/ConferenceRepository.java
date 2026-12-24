package com.eventosfisi.conference;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ConferenceRepository {

    private final JdbcClient jdbc;

    ConferenceRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** In the order they were added. */
    List<ScheduledConference> findAll() {
        return jdbc.sql("""
                SELECT r.location,
                    concat_ws(' ', s.first_names, s.paternal_surname, s.maternal_surname) AS speaker,
                    c.day, c.start_time, c.end_time
                FROM scheduled_conference c
                JOIN speaker s ON s.code = c.speaker_code
                JOIN room r ON r.id = c.room_id
                ORDER BY c.id
                """).query(ScheduledConference.class).list();
    }
}
