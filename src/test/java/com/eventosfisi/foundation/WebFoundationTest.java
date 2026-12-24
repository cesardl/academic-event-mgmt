package com.eventosfisi.foundation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventosfisi.IntegrationTest;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class WebFoundationTest {

    private static final Pattern LOCAL_ASSET = Pattern.compile("(?:href|src)=\"(/[^\"]+)\"");

    @Autowired
    private MockMvc mvc;

    @Test
    void healthIsPublicAndHidesDetails() throws Exception {
        var body = mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(body).contains("\"status\":\"UP\"").doesNotContain("PostgreSQL");
    }

    @Test
    void homePageIsPublic() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
    }

    /** Fails when the Bootstrap version in index.html differs from the one in pom.xml. */
    @Test
    void everyAssetOfTheHomePageIsPublicAndExists() throws Exception {
        var html = mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        var assets = LOCAL_ASSET.matcher(html).results().map((MatchResult match) -> match.group(1))
                .filter(path -> !path.equals("/")).toList();

        assertThat(assets).anyMatch(path -> path.contains("bootstrap"));
        for (var asset : assets) {
            mvc.perform(get(asset)).andExpect(status().isOk());
        }
    }

    @Test
    void pagesOnlyRunTheirOwnScripts() throws Exception {
        mvc.perform(get("/index.html"))
                .andExpect(header().string("Content-Security-Policy",
                        "default-src 'self'; img-src 'self' data:"));
    }

    @Test
    void unlistedPathsNeedASession() throws Exception {
        mvc.perform(get("/api/anything"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(""));
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    void writesWithoutACsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/actuator/health")).andExpect(status().isForbidden());
    }

    /** The exchange used by js/api.js: the token arrives in a cookie and returns in a header. */
    @Test
    void homePageProvidesTheCsrfToken() throws Exception {
        var token = mvc.perform(get("/")).andReturn().getResponse().getCookie("XSRF-TOKEN");

        assertThat(token).isNotNull();
        mvc.perform(post("/api/logout").cookie(token).header("X-XSRF-TOKEN", token.getValue()))
                .andExpect(status().isNoContent());
    }

    /** Otherwise every server error would reach anonymous users as a 401. */
    @Test
    void errorPagesAreNotHiddenBehindTheLogin() throws Exception {
        mvc.perform(get("/error").with(request -> {
            request.setDispatcherType(DispatcherType.ERROR);
            request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
            return request;
        })).andExpect(status().isInternalServerError());
    }
}
