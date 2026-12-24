package com.eventosfisi;

import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

public final class Csrf {

    private Csrf() {
    }

    /**
     * Sends the token as the browser does, in a cookie and a header. Use it instead of csrf() from
     * Spring Security, which replaces the token repository of the application that all tests share.
     */
    public static RequestPostProcessor csrf() {
        return request -> {
            request.setCookies(new Cookie("XSRF-TOKEN", "test-token"));
            request.addHeader("X-XSRF-TOKEN", "test-token");
            return request;
        };
    }
}
