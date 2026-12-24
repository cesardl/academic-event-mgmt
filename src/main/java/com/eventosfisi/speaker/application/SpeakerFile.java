package com.eventosfisi.speaker.application;

/** A file with the name its speaker gave it. */
@SuppressWarnings("java:S6218") // Files are never compared, so equality by content is not needed.
public record SpeakerFile(String name, byte[] content) {
}
