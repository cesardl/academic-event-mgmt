package com.eventosfisi.speaker.application;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
class CredentialGenerator {

    private static final int LENGTH = 8;

    /** Letters and digits that are not easily confused when copied by hand. */
    private static final String UNAMBIGUOUS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final SecureRandom random = new SecureRandom();

    /** The name must contain at least one letter. */
    String codeFrom(String name) {
        return pick(name.codePoints().filter(Character::isLetter).toArray());
    }

    String randomText() {
        return pick(UNAMBIGUOUS.codePoints().toArray());
    }

    private String pick(int[] characters) {
        var text = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            text.appendCodePoint(characters[random.nextInt(characters.length)]);
        }
        return text.toString();
    }
}
