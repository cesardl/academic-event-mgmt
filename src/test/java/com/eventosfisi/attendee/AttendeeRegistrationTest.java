package com.eventosfisi.attendee;

import static com.eventosfisi.Csrf.csrf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class AttendeeRegistrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private JsonMapper json;

    @Test
    void savesEveryField() throws Exception {
        register(Map.of(
                "maternalSurname", "Rojas", "email", "ana@example.com", "address", "Calle 1",
                "phone", "5551234", "city", "Lima", "province", "Lima", "country", "Peru",
                "institution", "UNMSM", "jobTitle", "Docente", "attendeeTypeId", 2))
                .andExpect(status().isCreated());

        var saved = jdbc.sql("""
                SELECT code, first_names, paternal_surname, maternal_surname, email, address, phone, city, province,
                    country, institution, job_title, attendee_type_id, national_id, sex, birth_date::text AS birth_date
                FROM attendee""").query().singleRow();
        assertThat(saved.values()).containsExactly(1, "Ana", "Quispe", "Rojas", "ana@example.com", "Calle 1",
                "5551234", "Lima", "Lima", "Peru", "UNMSM", "Docente", 2, "12345678", "F", "2000-01-31");
    }

    /** R2: the 11th registration used to fail. */
    @Test
    void codesAreConsecutiveBeyondTen() throws Exception {
        var codes = new ArrayList<Integer>();
        for (int i = 1; i <= 12; i++) {
            codes.add(registeredCode("0000" + i));
        }

        assertThat(codes).containsExactlyElementsOf(IntStream.rangeClosed(1, 12).boxed().toList());
    }

    @Test
    void failedRegistrationsDoNotUseUpCodes() throws Exception {
        assertThat(registeredCode("00001")).isEqualTo(1);
        register(Map.of("nationalId", "00002", "sex", "X")).andExpect(status().isBadRequest());

        assertThat(registeredCode("00002")).isEqualTo(2);
    }

    /** Runs without the test transaction, so that the registrations really compete. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void simultaneousRegistrationsGetDifferentConsecutiveCodes() throws Exception {
        try (var executor = Executors.newFixedThreadPool(8)) {
            var registrations = IntStream.rangeClosed(1, 24)
                    .<Callable<Integer>>mapToObj(i -> () -> registeredCode("race" + i)).toList();
            var codes = new ArrayList<Integer>();
            for (var result : executor.invokeAll(registrations)) {
                codes.add(result.get());
            }

            assertThat(codes).containsExactlyInAnyOrderElementsOf(IntStream.rangeClosed(1, 24).boxed().toList());
        } finally {
            jdbc.sql("DELETE FROM attendee").update();
        }
    }

    /** R1: every date was rejected. */
    @ParameterizedTest
    @ValueSource(strings = {"1930-01-01", "2000-01-31", "2000-02-29", "2004-02-29", "1999-12-31", "2001-04-30"})
    void acceptsDatesThatExist(String date) throws Exception {
        register(Map.of("birthDate", date)).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2001-02-29", "2000-02-30", "2001-04-31", "2000-13-01", "31-01-2000", "2000/01/31"})
    void rejectsDatesThatDoNotExist(String date) throws Exception {
        register(Map.of("birthDate", date)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({
            "birthDate, 1929-12-31", "birthDate, 2999-01-01", "birthDate,",
            "password, 123456789012345678901", "password, 1234567", "password, '         '", "password,",
            "email, anaexample.com", "email, a@b@example.com",
            "nationalId, ' '", "firstNames, ' '", "paternalSurname,", "sex, X", "sex,", "attendeeTypeId,"})
    void rejectsInvalidFieldsByName(String field, String value) throws Exception {
        var changes = new HashMap<String, Object>();
        changes.put(field, value);

        register(changes)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).isNotEmpty());
    }

    @Test
    void acceptsPasswordsOfTwentyCharacters() throws Exception {
        register(Map.of("password", "12345678901234567890")).andExpect(status().isCreated());
    }

    @Test
    void rejectsUnknownAttendeeTypes() throws Exception {
        register(Map.of("attendeeTypeId", 99)).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsANationalIdAlreadyRegistered() throws Exception {
        register(Map.of()).andExpect(status().isCreated());

        register(Map.of())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un asistente con ese DNI."));
    }

    @Test
    void hashesThePasswordAndNeverLogsIt(CapturedOutput output) throws Exception {
        register(Map.of("password", "Secreto-1234")).andExpect(status().isCreated());

        assertThat(jdbc.sql("SELECT encoded_password FROM attendee").query(String.class).single())
                .startsWith("{bcrypt}");
        assertThat(output.getAll()).doesNotContain("Secreto-1234");
    }

    @Test
    void listsTheAttendeeTypesForTheForm() throws Exception {
        mvc.perform(get("/api/attendees/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(1, 2, 3)))
                .andExpect(jsonPath("$[0].description").value("Alumno universitario"));
    }

    private int registeredCode(String nationalId) throws Exception {
        var body = register(Map.of("nationalId", nationalId))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.code");
    }

    private ResultActions register(Map<String, ?> changes) throws Exception {
        var attendee = new HashMap<String, Object>(Map.of(
                "nationalId", "12345678", "firstNames", "Ana", "paternalSurname", "Quispe", "password", "Secreto1",
                "birthDate", "2000-01-31", "sex", "F", "attendeeTypeId", 1));
        attendee.putAll(changes);
        return mvc.perform(post("/api/attendees").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(attendee)));
    }
}
