package com.eventosfisi.foundation.security;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * Everything needs a session unless it is listed here. Speakers and attendees are separate accounts,
 * so each kind has its own filter chain with its own login. They share the logout and the session,
 * which holds one account until it ends.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    private static final String CONTENT_SECURITY_POLICY = "default-src 'self'; img-src 'self' data:";

    @Bean
    @Order(1)
    SecurityFilterChain attendeeFilterChain(HttpSecurity http,
            @Qualifier("attendeeLoginService") UserDetailsService attendees) throws Exception {
        http
                .securityMatcher("/api/attendees/**")
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/attendees").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/attendees/types").permitAll()
                        .anyRequest().hasRole("ATTENDEE"));
        return withLogin(http, "/api/attendees/login", attendees);
    }

    /** Also covers every path that no other chain matches. */
    @Bean
    @Order(2)
    SecurityFilterChain mainFilterChain(HttpSecurity http,
            @Qualifier("speakerLoginService") UserDetailsService speakers) throws Exception {
        http
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/css/**", "/js/**", "/img/**",
                                "/webjars/**", "/actuator/health", "/api/session",
                                "/api/conferences/upcoming").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/speakers").permitAll()
                        .requestMatchers("/api/speakers/**").hasRole("SPEAKER")
                        .requestMatchers("/api/conferences").hasRole("ATTENDEE")
                        .anyRequest().authenticated())
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return withLogin(http, "/api/speakers/login", speakers);
    }

    private static SecurityFilterChain withLogin(HttpSecurity http, String loginPath, UserDetailsService accounts)
            throws Exception {
        var unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        return http
                .userDetailsService(accounts)
                .addFilterBefore(new ActiveSessionLoginFilter(loginPath), UsernamePasswordAuthenticationFilter.class)
                .formLogin(login -> login
                        .loginProcessingUrl(loginPath)
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value()))
                        // Only wrong credentials become a 401; a database failure stays a server error.
                        .failureHandler(new AuthenticationEntryPointFailureHandler(unauthorized)))
                .csrf(CsrfConfigurer::spa)
                // There are no redirects after login, so rejected requests need not open a session.
                .requestCache(RequestCacheConfigurer::disable)
                .exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized))
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY)))
                .build();
    }

    /** Reads any known format, including {noop} for imported passwords, and writes bcrypt. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
