package com.eventosfisi.speaker.application;

import com.eventosfisi.speaker.infrastructure.SpeakerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Lets Spring Security read speaker accounts, and re-hash imported passwords after a login. */
@Service
class SpeakerLoginService implements UserDetailsService, UserDetailsPasswordService {

    private final SpeakerRepository speakers;

    SpeakerLoginService(SpeakerRepository speakers) {
        this.speakers = speakers;
    }

    @Override
    public UserDetails loadUserByUsername(String code) {
        return speakers.findAccount(code)
                .map(account -> account(account.code(), account.encodedPassword()))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown speaker"));
    }

    @Override
    public UserDetails updatePassword(UserDetails speaker, String encodedPassword) {
        speakers.updatePassword(speaker.getUsername(), encodedPassword);
        return account(speaker.getUsername(), encodedPassword);
    }

    private static UserDetails account(String code, String encodedPassword) {
        return User.withUsername(code).password(encodedPassword).roles("SPEAKER").build();
    }
}
