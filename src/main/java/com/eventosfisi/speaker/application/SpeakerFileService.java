package com.eventosfisi.speaker.application;

import com.eventosfisi.speaker.infrastructure.SpeakerRepository;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Each speaker has one file; a new one replaces it. */
@Service
public class SpeakerFileService {

    private static final int MAX_BYTES = 512 * 1024;
    private static final int MAX_NAME_LENGTH = 250;

    private static final byte[] PDF = HexFormat.of().parseHex("255044462D");
    private static final byte[] OFFICE_97 = HexFormat.of().parseHex("D0CF11E0A1B11AE1");
    private static final byte[] ZIP = HexFormat.of().parseHex("504B0304");

    /**
     * How the content of each accepted type begins.
     * ponytail: any ZIP renamed to .docx passes; look inside it if files are ever opened by the server.
     */
    private static final Map<String, byte[]> FIRST_BYTES_BY_EXTENSION = Map.of(
            "pdf", PDF, "doc", OFFICE_97, "ppt", OFFICE_97, "docx", ZIP, "pptx", ZIP);

    private final SpeakerRepository speakers;
    private final SpeakerFileStorage storage;

    SpeakerFileService(SpeakerRepository speakers, SpeakerFileStorage storage) {
        this.speakers = speakers;
        this.storage = storage;
    }

    public void replaceFile(String speakerCode, String submittedName, byte[] content) {
        var name = lastPart(submittedName);
        var extension = extensionOf(name);
        validate(name, extension, content);

        var storedName = storage.save(content, extension);
        try {
            speakers.replaceFile(speakerCode, name, storedName).ifPresent(storage::delete);
        } catch (RuntimeException exception) {
            storage.delete(storedName);
            throw exception;
        }
    }

    /** Returns empty when the speaker has not uploaded a file, or the storage no longer has it. */
    public Optional<SpeakerFile> currentFile(String speakerCode) {
        return speakers.findFile(speakerCode).flatMap(file -> storage.read(file.storedName())
                .map(content -> new SpeakerFile(file.name(), content)));
    }

    private static void validate(String name, String extension, byte[] content) {
        var firstBytes = FIRST_BYTES_BY_EXTENSION.get(extension);
        if (firstBytes == null || !startsWith(content, firstBytes)) {
            throw new InvalidFileException("El archivo debe ser PDF, PowerPoint o Word.");
        }
        if (content.length > MAX_BYTES) {
            throw new InvalidFileException("El archivo no debe superar los 512 KB.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidFileException("El nombre del archivo es demasiado largo.");
        }
    }

    /** Some clients send a full path, with the separators of their own system. */
    private static String lastPart(String submittedName) {
        return submittedName.substring(Math.max(submittedName.lastIndexOf('/'), submittedName.lastIndexOf('\\')) + 1);
    }

    private static String extensionOf(String name) {
        var dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean startsWith(byte[] content, byte[] prefix) {
        return content.length >= prefix.length
                && Arrays.equals(content, 0, prefix.length, prefix, 0, prefix.length);
    }
}
