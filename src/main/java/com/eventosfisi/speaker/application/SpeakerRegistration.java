package com.eventosfisi.speaker.application;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** What a person fills in to register as a speaker. Lengths match the speaker table. */
public record SpeakerRegistration(
        @NotBlank @Size(max = 8) String nationalId,
        @NotBlank @Size(max = 45)
        @Pattern(regexp = ".*\\p{L}.*", message = "debe contener al menos una letra") String firstNames,
        @NotBlank @Size(max = 45) String paternalSurname,
        @Size(max = 45) String maternalSurname,
        @Email @Size(max = 45) String email,
        @Size(max = 45) String province,
        @Size(max = 45) String city,
        @Size(max = 45) String country,
        @Size(max = 60) String address,
        @Size(max = 45) String phone,
        @NotNull @Past LocalDate birthDate,
        @NotNull @Pattern(regexp = "[MF]") String sex,
        @Size(max = 45) String institution,
        @Size(max = 45) String jobTitle) {
}
