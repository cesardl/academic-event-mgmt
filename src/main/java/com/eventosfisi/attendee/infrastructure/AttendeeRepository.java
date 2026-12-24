package com.eventosfisi.attendee.infrastructure;

import com.eventosfisi.attendee.application.AttendeeProfile;
import com.eventosfisi.attendee.application.AttendeeRegistration;
import com.eventosfisi.attendee.application.AttendeeType;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AttendeeRepository {

    private final JdbcClient jdbc;

    AttendeeRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Saves the attendee with the highest code plus one, starting at 1, and returns it. Returns
     * empty, saving nothing, when a simultaneous registration took that code first.
     */
    public Optional<Integer> insertWithNextCode(String encodedPassword, AttendeeRegistration attendee) {
        return jdbc.sql("""
                INSERT INTO attendee (code, encoded_password, national_id, first_names, paternal_surname,
                    maternal_surname, email, province, city, country, address, phone, birth_date, sex,
                    institution, job_title, attendee_type_id)
                VALUES ((SELECT coalesce(max(code), 0) + 1 FROM attendee), :encodedPassword, :nationalId,
                    :firstNames, :paternalSurname, :maternalSurname, :email, :province, :city, :country,
                    :address, :phone, :birthDate, :sex, :institution, :jobTitle, :attendeeTypeId)
                ON CONFLICT (code) DO NOTHING
                RETURNING code
                """)
                .param("encodedPassword", encodedPassword)
                .param("nationalId", attendee.nationalId())
                .param("firstNames", attendee.firstNames())
                .param("paternalSurname", attendee.paternalSurname())
                .param("maternalSurname", attendee.maternalSurname())
                .param("email", attendee.email())
                .param("province", attendee.province())
                .param("city", attendee.city())
                .param("country", attendee.country())
                .param("address", attendee.address())
                .param("phone", attendee.phone())
                .param("birthDate", attendee.birthDate())
                .param("sex", attendee.sex())
                .param("institution", attendee.institution())
                .param("jobTitle", attendee.jobTitle())
                .param("attendeeTypeId", attendee.attendeeTypeId())
                .query(Integer.class).optional();
    }

    public Optional<Account> findAccountByCode(int code) {
        return jdbc.sql("SELECT code, encoded_password FROM attendee WHERE code = ?")
                .param(code).query(Account.class).optional();
    }

    /** Ignores case, like the codes of speakers. */
    public Optional<Account> findAccountByUsername(String username) {
        return jdbc.sql("SELECT code, encoded_password FROM attendee WHERE lower(username) = lower(?)")
                .param(username).query(Account.class).optional();
    }

    public void updatePassword(int code, String encodedPassword) {
        jdbc.sql("UPDATE attendee SET encoded_password = ? WHERE code = ?")
                .params(encodedPassword, code).update();
    }

    public AttendeeProfile profile(int code) {
        return jdbc.sql("SELECT code, first_names, paternal_surname FROM attendee WHERE code = ?")
                .param(code).query(AttendeeProfile.class).single();
    }

    public List<AttendeeType> types() {
        return jdbc.sql("SELECT id, description FROM attendee_type ORDER BY id")
                .query(AttendeeType.class).list();
    }

    public record Account(int code, String encodedPassword) {
    }
}
