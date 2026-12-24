package com.eventosfisi.speaker.application;

/** The storage of speaker files cannot be reached, or refused an operation. */
public class FileStorageException extends RuntimeException {

    public FileStorageException(Throwable cause) {
        super("The storage of speaker files failed", cause);
    }
}
