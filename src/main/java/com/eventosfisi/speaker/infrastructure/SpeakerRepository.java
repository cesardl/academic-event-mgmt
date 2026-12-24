package com.eventosfisi.speaker.infrastructure;

import com.eventosfisi.speaker.application.SpeakerProfile;
import com.eventosfisi.speaker.application.SpeakerRegistration;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SpeakerRepository {

    private final JdbcClient jdbc;

    SpeakerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns false, saving nothing, when the code is taken. */
    public boolean insert(String code, String encodedPassword, SpeakerRegistration speaker) {
        return jdbc.sql("""
                INSERT INTO speaker (code, encoded_password, national_id, first_names, paternal_surname,
                    maternal_surname, email, province, city, country, address, phone, birth_date, sex,
                    institution, job_title)
                VALUES (:code, :encodedPassword, :nationalId, :firstNames, :paternalSurname,
                    :maternalSurname, :email, :province, :city, :country, :address, :phone, :birthDate, :sex,
                    :institution, :jobTitle)
                ON CONFLICT (lower(code)) DO NOTHING
                """)
                .param("code", code)
                .param("encodedPassword", encodedPassword)
                .param("nationalId", speaker.nationalId())
                .param("firstNames", speaker.firstNames())
                .param("paternalSurname", speaker.paternalSurname())
                .param("maternalSurname", speaker.maternalSurname())
                .param("email", speaker.email())
                .param("province", speaker.province())
                .param("city", speaker.city())
                .param("country", speaker.country())
                .param("address", speaker.address())
                .param("phone", speaker.phone())
                .param("birthDate", speaker.birthDate())
                .param("sex", speaker.sex())
                .param("institution", speaker.institution())
                .param("jobTitle", speaker.jobTitle())
                .update() == 1;
    }

    /** The code ignores case, as it always did. */
    public Optional<Account> findAccount(String code) {
        return jdbc.sql("SELECT code, encoded_password FROM speaker WHERE lower(code) = lower(?)")
                .param(code).query(Account.class).optional();
    }

    public void updatePassword(String code, String encodedPassword) {
        jdbc.sql("UPDATE speaker SET encoded_password = ? WHERE code = ?")
                .params(encodedPassword, code).update();
    }

    public SpeakerProfile profile(String code) {
        return jdbc.sql("SELECT code, first_names, paternal_surname, file_name FROM speaker WHERE code = ?")
                .param(code).query(SpeakerProfile.class).single();
    }

    /** Returns the stored name of the file that was replaced, if there was one. */
    public Optional<String> replaceFile(String code, String fileName, String storedFileName) {
        return jdbc.sql("""
                UPDATE speaker SET file_name = ?, stored_file_name = ? WHERE code = ?
                RETURNING old.stored_file_name
                """)
                .params(fileName, storedFileName, code).query(String.class).optional();
    }

    public Optional<FileNames> findFile(String code) {
        return jdbc.sql("""
                SELECT file_name AS name, stored_file_name AS stored_name FROM speaker
                WHERE code = ? AND stored_file_name IS NOT NULL
                """)
                .param(code).query(FileNames.class).optional();
    }

    /** The name the speaker gave to the file, and the one it has in the storage. */
    public record FileNames(String name, String storedName) {
    }

    public record Account(String code, String encodedPassword) {
    }
}
