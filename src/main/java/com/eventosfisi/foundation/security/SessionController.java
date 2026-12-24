package com.eventosfisi.foundation.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Stream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the front end what to show. Access to each path is decided in SecurityConfig. */
@RestController
class SessionController {

    @GetMapping("/api/session")
    CurrentSession current(HttpServletRequest request) {
        return new CurrentSession(Stream.of("SPEAKER", "ATTENDEE")
                .filter(request::isUserInRole).findFirst().orElse(null));
    }

    /** The role is null when nobody is signed in. */
    record CurrentSession(String role) {
    }
}
