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

    /** By date and time, and then those without a date. */
    List<ScheduledConference> findAll() {
        return jdbc.sql("""
                SELECT c.title, r.location,
                    concat_ws(' ', s.first_names, s.paternal_surname, s.maternal_surname) AS speaker,
                    c.event_date AS date, c.day, c.start_time, c.end_time
                FROM scheduled_conference c
                JOIN speaker s ON s.code = c.speaker_code
                JOIN room r ON r.id = c.room_id
                ORDER BY c.event_date, c.start_time, c.id
                """).query(ScheduledConference.class).list();
    }

    /** From today on, by date and time. Today is the date at the university, wherever the servers are. */
    List<UpcomingEvent> findUpcoming() {
        return jdbc.sql("""
                SELECT c.title, c.description, c.event_date AS date, c.start_time, c.end_time, r.location
                FROM scheduled_conference c
                JOIN room r ON r.id = c.room_id
                WHERE c.event_date >= (now() AT TIME ZONE 'America/Lima')::date
                ORDER BY c.event_date, c.start_time, c.id
                """).query(UpcomingEvent.class).list();
    }
}
