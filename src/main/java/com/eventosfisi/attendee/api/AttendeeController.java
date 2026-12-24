package com.eventosfisi.attendee.api;

import com.eventosfisi.attendee.application.AttendeeProfile;
import com.eventosfisi.attendee.application.AttendeeRegistration;
import com.eventosfisi.attendee.application.AttendeeService;
import com.eventosfisi.attendee.application.AttendeeType;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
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
@RequestMapping("/api/attendees")
class AttendeeController {

    private final AttendeeService attendees;

    AttendeeController(AttendeeService attendees) {
        this.attendees = attendees;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RegisteredAttendee register(@Valid @RequestBody AttendeeRegistration registration) {
        return new RegisteredAttendee(attendees.register(registration));
    }

    @GetMapping("/me")
    AttendeeProfile me(Principal attendee) {
        return attendees.profile(Integer.parseInt(attendee.getName()));
    }

    @GetMapping("/types")
    List<AttendeeType> types() {
        return attendees.types();
    }

    @ExceptionHandler
    ProblemDetail nationalIdTaken(DuplicateKeyException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe un asistente con ese DNI.");
    }

    /** Everything else is validated before, so this is an attendee type that does not exist. */
    @ExceptionHandler
    ProblemDetail unknownType(DataIntegrityViolationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La procedencia no es válida.");
    }

    record RegisteredAttendee(int code) {
    }
}
