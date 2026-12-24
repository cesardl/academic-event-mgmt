package com.eventosfisi.speaker.application;

/** The file name is null until the speaker uploads one. */
public record SpeakerProfile(String code, String firstNames, String paternalSurname, String fileName) {
}
