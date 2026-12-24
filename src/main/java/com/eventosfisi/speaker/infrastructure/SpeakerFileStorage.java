package com.eventosfisi.speaker.infrastructure;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Keeps files in one folder under generated names, so names from users never become paths. */
@Component
public class SpeakerFileStorage {

    private static final Logger LOG = LoggerFactory.getLogger(SpeakerFileStorage.class);

    private final Path directory;

    SpeakerFileStorage(@Value("${eventosfisi.upload-dir}") Path directory) throws IOException {
        this.directory = Files.createDirectories(directory.toAbsolutePath());
        LOG.info("Speaker files are stored in {}", this.directory);
    }

    /** Returns the name to use with {@link #delete}. The extension must come from a fixed list. */
    public String save(byte[] content, String extension) {
        var name = UUID.randomUUID() + "." + extension;
        try {
            Files.write(directory.resolve(name), content);
        } catch (IOException exception) {
            delete(name);
            throw new UncheckedIOException(exception);
        }
        return name;
    }

    /** A file that cannot be deleted is only logged: nothing refers to it any more. */
    public void delete(String name) {
        try {
            Files.deleteIfExists(directory.resolve(name));
        } catch (IOException exception) {
            LOG.warn("Could not delete the unused file {}", name, exception);
        }
    }
}
