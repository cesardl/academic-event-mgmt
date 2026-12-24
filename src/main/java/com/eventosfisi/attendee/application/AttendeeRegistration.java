package com.eventosfisi.attendee.application;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** What a person fills in to register as an attendee. Lengths match the attendee table. */
public record AttendeeRegistration(
        @NotBlank @Size(max = 45) String nationalId,
        @NotBlank @Size(max = 45) String firstNames,
        @NotBlank @Size(max = 45) String paternalSurname,
        @Size(max = 45) String maternalSurname,
        @NotBlank @Size(min = 8, max = 20) String password,
        @Email @Size(max = 45) String email,
        @Size(max = 45) String province,
        @Size(max = 45) String city,
        @Size(max = 45) String country,
        @Size(max = 45) String address,
        @Size(max = 45) String phone,
        @NotNull @Past @NotBefore("1930-01-01") LocalDate birthDate,
        @NotNull @Pattern(regexp = "[MF]") String sex,
        @Size(max = 45) String institution,
        @Size(max = 45) String jobTitle,
        @NotNull Integer attendeeTypeId) {

    /** Leaves the password out, in case a registration is ever logged. */
    @Override
    public String toString() {
        return "AttendeeRegistration[nationalId=" + nationalId + "]";
    }
}
