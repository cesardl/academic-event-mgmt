package com.eventosfisi.attendee.application;

import com.eventosfisi.attendee.infrastructure.AttendeeRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AttendeeService {

    private final AttendeeRepository attendees;
    private final PasswordEncoder passwordEncoder;

    AttendeeService(AttendeeRepository attendees, PasswordEncoder passwordEncoder) {
        this.attendees = attendees;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Returns the new attendee's code. Throws DuplicateKeyException when the national ID is already
     * registered.
     */
    public int register(AttendeeRegistration registration) {
        var encodedPassword = passwordEncoder.encode(registration.password());

        // Each failed attempt means that somebody else has just registered, so this ends.
        Optional<Integer> code;
        do {
            code = attendees.insertWithNextCode(encodedPassword, registration);
        } while (code.isEmpty());
        return code.get();
    }

    public AttendeeProfile profile(int code) {
        return attendees.profile(code);
    }

    public List<AttendeeType> types() {
        return attendees.types();
    }
}
