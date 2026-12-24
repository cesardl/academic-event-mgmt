package com.eventosfisi.conference;

import java.time.LocalDate;

/** Times are free text, as in the recovered schema. So is the day, which is used when there is no date. */
record ScheduledConference(String title, String location, String speaker, LocalDate date, String day,
        String startTime, String endTime) {
}
