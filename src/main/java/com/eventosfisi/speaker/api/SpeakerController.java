package com.eventosfisi.speaker.api;

import com.eventosfisi.speaker.application.SpeakerCredentials;
import com.eventosfisi.speaker.application.SpeakerProfile;
import com.eventosfisi.speaker.application.SpeakerRegistration;
import com.eventosfisi.speaker.application.SpeakerService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Login and logout are handled by Spring Security; see SecurityConfig. */
@RestController
@RequestMapping("/api/speakers")
class SpeakerController {

    private final SpeakerService speakers;

    SpeakerController(SpeakerService speakers) {
        this.speakers = speakers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SpeakerCredentials register(@Valid @RequestBody SpeakerRegistration registration) {
        return speakers.register(registration);
    }

    @GetMapping("/me")
    SpeakerProfile me(Principal speaker) {
        return speakers.profile(speaker.getName());
    }

    @ExceptionHandler
    ProblemDetail nationalIdTaken(DuplicateKeyException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe un ponente con ese DNI.");
    }
}
