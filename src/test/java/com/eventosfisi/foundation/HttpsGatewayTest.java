package com.eventosfisi.foundation;

import static org.assertj.core.api.Assertions.assertThat;

import com.eventosfisi.IntegrationTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/** Uses a real server because Tomcat, not Spring, reads the headers of the gateway. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(IntegrationTest.Containers.class)
class HttpsGatewayTest {

    @LocalServerPort
    private int port;

    @Test
    void aRequestThatReachedTheGatewayOverHttpsIsSecure() throws Exception {
        var response = homePage("https");

        assertThat(response.headers().firstValue("Set-Cookie").orElseThrow()).contains("; Secure");
        assertThat(response.headers().firstValue("Strict-Transport-Security")).isPresent();
    }

    /** Browsers would not return a secure cookie to http://localhost in every case. */
    @Test
    void aRequestOverPlainHttpIsNot() throws Exception {
        var response = homePage("http");

        assertThat(response.headers().firstValue("Set-Cookie").orElseThrow()).doesNotContain("Secure");
        assertThat(response.headers().firstValue("Strict-Transport-Security")).isEmpty();
    }

    private HttpResponse<Void> homePage(String originalScheme) throws Exception {
        try (var client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/"))
                    .header("X-Forwarded-Proto", originalScheme).build();
            return client.send(request, HttpResponse.BodyHandlers.discarding());
        }
    }
}
