package com.eventosfisi.foundation.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Answers 409 to a login from a browser that already has a session. Otherwise the new account would
 * replace the current one without a warning, even one of the other kind.
 */
class ActiveSessionLoginFilter extends OncePerRequestFilter {

    private final RequestMatcher login;

    ActiveSessionLoginFilter(String loginPath) {
        this.login = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, loginPath);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (login.matches(request) && SecurityContextHolder.getContext().getAuthentication() != null) {
            response.setStatus(HttpStatus.CONFLICT.value());
            return;
        }
        chain.doFilter(request, response);
    }
}
