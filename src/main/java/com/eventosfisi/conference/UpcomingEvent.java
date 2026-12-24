package com.eventosfisi.conference;

import java.time.LocalDate;

/** What anyone can see of a conference. */
record UpcomingEvent(String title, String description, LocalDate date, String startTime, String endTime,
        String location) {
}
