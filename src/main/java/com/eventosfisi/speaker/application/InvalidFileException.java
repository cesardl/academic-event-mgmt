package com.eventosfisi.speaker.application;

/** The message is shown to the speaker. */
public class InvalidFileException extends RuntimeException {

    InvalidFileException(String message) {
        super(message);
    }
}
