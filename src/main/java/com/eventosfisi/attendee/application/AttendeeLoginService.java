package com.eventosfisi.attendee.application;

import com.eventosfisi.attendee.infrastructure.AttendeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Lets Spring Security read attendee accounts, and re-hash imported passwords after a login. Attendees
 * identify themselves with their code or, if they have one, their username. The session keeps the code.
 */
@Service
class AttendeeLoginService implements UserDetailsService, UserDetailsPasswordService {

    private final AttendeeRepository attendees;

    AttendeeLoginService(AttendeeRepository attendees) {
        this.attendees = attendees;
    }

    @Override
    public UserDetails loadUserByUsername(String codeOrUsername) {
        var account = codeOrUsername.matches("[0-9]{1,9}")
                ? attendees.findAccountByCode(Integer.parseInt(codeOrUsername))
                : attendees.findAccountByUsername(codeOrUsername);
        return account.map(found -> account(String.valueOf(found.code()), found.encodedPassword()))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown attendee"));
    }

    @Override
    public UserDetails updatePassword(UserDetails attendee, String encodedPassword) {
        attendees.updatePassword(Integer.parseInt(attendee.getUsername()), encodedPassword);
        return account(attendee.getUsername(), encodedPassword);
    }

    private static UserDetails account(String code, String encodedPassword) {
        return User.withUsername(code).password(encodedPassword).roles("ATTENDEE").build();
    }
}
