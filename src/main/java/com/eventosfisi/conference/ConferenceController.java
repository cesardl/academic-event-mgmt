package com.eventosfisi.conference;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ConferenceController {

    private final ConferenceRepository conferences;

    ConferenceController(ConferenceRepository conferences) {
        this.conferences = conferences;
    }

    @GetMapping("/api/conferences")
    List<ScheduledConference> list() {
        return conferences.findAll();
    }

    @GetMapping("/api/conferences/upcoming")
    List<UpcomingEvent> upcoming() {
        return conferences.findUpcoming();
    }
}
