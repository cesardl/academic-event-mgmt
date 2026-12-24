package com.eventosfisi.attendee.application;

import com.eventosfisi.attendee.infrastructure.AttendeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Lets Spring Security read attendee accounts, and re-hash imported passwords after a login. */
@Service
class AttendeeLoginService implements UserDetailsService, UserDetailsPasswordService {

    private final AttendeeRepository attendees;

    AttendeeLoginService(AttendeeRepository attendees) {
        this.attendees = attendees;
    }

    @Override
    public UserDetails loadUserByUsername(String code) {
        // Anything that is not a code would fail to convert, and look like a server error.
        if (!code.matches("[0-9]{1,9}")) {
            throw unknownAttendee();
        }
        return attendees.findEncodedPassword(Integer.parseInt(code))
                .map(encodedPassword -> account(code, encodedPassword))
                .orElseThrow(AttendeeLoginService::unknownAttendee);
    }

    @Override
    public UserDetails updatePassword(UserDetails attendee, String encodedPassword) {
        attendees.updatePassword(Integer.parseInt(attendee.getUsername()), encodedPassword);
        return account(attendee.getUsername(), encodedPassword);
    }

    private static UserDetails account(String code, String encodedPassword) {
        return User.withUsername(code).password(encodedPassword).roles("ATTENDEE").build();
    }

    private static UsernameNotFoundException unknownAttendee() {
        return new UsernameNotFoundException("Unknown attendee");
    }
}
