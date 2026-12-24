package com.eventosfisi.speaker.api;

import com.eventosfisi.speaker.application.FileStorageException;
import com.eventosfisi.speaker.application.InvalidFileException;
import com.eventosfisi.speaker.application.SpeakerCredentials;
import com.eventosfisi.speaker.application.SpeakerFileService;
import com.eventosfisi.speaker.application.SpeakerProfile;
import com.eventosfisi.speaker.application.SpeakerRegistration;
import com.eventosfisi.speaker.application.SpeakerService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Login and logout are handled by Spring Security; see SecurityConfig. */
@RestController
@RequestMapping("/api/speakers")
class SpeakerController {

    private static final Logger LOG = LoggerFactory.getLogger(SpeakerController.class);

    private final SpeakerService speakers;
    private final SpeakerFileService files;

    SpeakerController(SpeakerService speakers, SpeakerFileService files) {
        this.speakers = speakers;
        this.files = files;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SpeakerCredentials register(@Valid @RequestBody SpeakerRegistration registration) {
        return speakers.register(registration);
    }

    @GetMapping("/me")
    SpeakerProfile me(Principal speaker) {
        return speakers.profile(speaker.getName());
    }

    @PutMapping("/me/file")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void replaceFile(Principal speaker, @RequestParam MultipartFile file) throws IOException {
        files.replaceFile(speaker.getName(), file.getOriginalFilename(), file.getBytes());
    }

    @GetMapping("/me/file")
    ResponseEntity<byte[]> file(Principal speaker) {
        return files.currentFile(speaker.getName())
                .map(file -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                                .filename(file.name(), StandardCharsets.UTF_8).build().toString())
                        .body(file.content()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler
    ProblemDetail storageFailed(FileStorageException exception) {
        LOG.error("Speaker files are not available", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de archivos no está disponible.");
    }

    @ExceptionHandler
    ProblemDetail invalidFile(InvalidFileException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail nationalIdTaken(DuplicateKeyException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe un ponente con ese DNI.");
    }
}
