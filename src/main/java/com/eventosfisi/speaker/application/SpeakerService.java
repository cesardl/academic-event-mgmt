package com.eventosfisi.speaker.application;

import com.eventosfisi.speaker.infrastructure.SpeakerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SpeakerService {

    /** Short names allow few different codes. After this many attempts, stop using the name. */
    private static final int CODES_FROM_NAME = 10;

    private final SpeakerRepository speakers;
    private final CredentialGenerator generator;
    private final PasswordEncoder passwordEncoder;

    SpeakerService(SpeakerRepository speakers, CredentialGenerator generator, PasswordEncoder passwordEncoder) {
        this.speakers = speakers;
        this.generator = generator;
        this.passwordEncoder = passwordEncoder;
    }

    /** Throws DuplicateKeyException when the national ID is already registered. */
    public SpeakerCredentials register(SpeakerRegistration registration) {
        var password = generator.randomText();
        var encodedPassword = passwordEncoder.encode(password);

        var code = generator.codeFrom(registration.firstNames());
        for (int attempt = 1; !speakers.insert(code, encodedPassword, registration); attempt++) {
            code = attempt < CODES_FROM_NAME
                    ? generator.codeFrom(registration.firstNames())
                    : generator.randomText();
        }
        return new SpeakerCredentials(code, password);
    }

    public SpeakerProfile profile(String code) {
        return speakers.profile(code);
    }
}
