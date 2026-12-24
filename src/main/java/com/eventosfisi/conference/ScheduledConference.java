package com.eventosfisi.conference;

/** Days and times are free text, as in the recovered schema. */
record ScheduledConference(String location, String speaker, String day, String startTime, String endTime) {
}
