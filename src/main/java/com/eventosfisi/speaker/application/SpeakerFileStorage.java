package com.eventosfisi.speaker.application;

import java.util.Optional;

/** Where the content of speaker files is kept. Every method but delete may throw FileStorageException. */
public interface SpeakerFileStorage {

    /** Returns the generated name of the new file. The extension must come from a fixed list. */
    String save(byte[] content, String extension);

    /** Returns empty when there is no file with that generated name. */
    Optional<byte[]> read(String name);

    /** A file that cannot be deleted is only logged: nothing refers to it any more. */
    void delete(String name);
}
