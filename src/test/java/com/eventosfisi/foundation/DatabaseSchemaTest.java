package com.eventosfisi.foundation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eventosfisi.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;

@IntegrationTest
class DatabaseSchemaTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void attendeeTypesKeepTheirLegacyNumbers() {
        var types = jdbc.sql("SELECT id || ' ' || description FROM attendee_type ORDER BY id")
                .query(String.class).list();

        assertThat(types).containsExactly(
                "1 Alumno universitario", "2 Profesor universitario", "3 Ajeno a la facultad");
    }

    /** R2: the legacy code was text, so 9 was greater than 10 and the 11th registration failed. */
    @Test
    void highestAttendeeCodeIsNumeric() {
        insertAttendee(9, "00000009", 1);
        insertAttendee(10, "00000010", 1);

        var highest = jdbc.sql("SELECT max(code) FROM attendee").query(Integer.class).single();

        assertThat(highest).isEqualTo(10);
    }

    @Test
    void attendeeNationalIdIsUnique() {
        insertAttendee(1, "00000001", 1);

        assertThatThrownBy(() -> insertAttendee(2, "00000001", 1))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void attendeeTypeMustExist() {
        assertThatThrownBy(() -> insertAttendee(1, "00000001", 99))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void speakerNationalIdIsUnique() {
        insertSpeaker("speakera", "00000001", "Calle 1");

        assertThatThrownBy(() -> insertSpeaker("speakerb", "00000001", "Calle 1"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /** MySQL compared codes ignoring case; PostgreSQL does not unless told to. */
    @Test
    void speakerCodesDifferingOnlyInCaseAreDuplicates() {
        insertSpeaker("AbCdEfGh", "00000001", "Calle 1");

        assertThatThrownBy(() -> insertSpeaker("abcdefgh", "00000002", "Calle 1"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /** The legacy form accepted 60 characters, but the column held 45. */
    @Test
    void speakerAddressFitsTheFormLimit() {
        insertSpeaker("speakera", "00000001", "x".repeat(60));

        var address = jdbc.sql("SELECT address FROM speaker").query(String.class).single();

        assertThat(address).hasSize(60);
    }

    @Test
    void scheduledConferenceNeedsAnExistingSpeaker() {
        var roomId = jdbc.sql("INSERT INTO room (location) VALUES ('Auditorio') RETURNING id")
                .query(Integer.class).single();

        var insert = jdbc.sql("""
                INSERT INTO scheduled_conference (speaker_code, room_id) VALUES ('missing', ?)
                """).param(roomId);

        assertThatThrownBy(insert::update).isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insertAttendee(int code, String nationalId, int typeId) {
        jdbc.sql("""
                INSERT INTO attendee (code, national_id, encoded_password, birth_date, attendee_type_id)
                VALUES (?, ?, '{noop}test', DATE '2000-01-31', ?)
                """).params(code, nationalId, typeId).update();
    }

    private void insertSpeaker(String code, String nationalId, String address) {
        jdbc.sql("""
                INSERT INTO speaker (code, national_id, first_names, address, encoded_password, birth_date, sex)
                VALUES (?, ?, 'Test', ?, '{noop}test', DATE '2000-01-31', 'F')
                """).params(code, nationalId, address).update();
    }
}
