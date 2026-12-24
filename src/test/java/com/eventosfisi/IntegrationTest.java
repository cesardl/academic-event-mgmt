package com.eventosfisi;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Runs a test against the whole application, a real PostgreSQL and a real SFTP server. The database is
 * rolled back after each test, the files are not. All annotated classes share one application context
 * and its containers.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(IntegrationTest.Containers.class)
public @interface IntegrationTest {

    String SFTP_USER = "test";
    String SFTP_PASSWORD = "Sftp-test-password";

    @TestConfiguration(proxyBeanMethods = false)
    class Containers {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18.7");
        }

        /** The same image as in compose.yaml. */
        @Bean
        GenericContainer<?> sftp() {
            return new GenericContainer<>("atmoz/sftp:alpine"
                    + "@sha256:cf3fbb95fb4577657af5962164a3dc020df68d56ad416014f5b9fafdec62dbb3")
                    .withEnv("SFTP_USERS", SFTP_USER + ":" + SFTP_PASSWORD + ":1001:100:files")
                    .withExposedPorts(22);
        }

        @Bean
        DynamicPropertyRegistrar sftpProperties(GenericContainer<?> sftp) {
            return registry -> {
                registry.add("eventosfisi.sftp.host", sftp::getHost);
                registry.add("eventosfisi.sftp.port", sftp::getFirstMappedPort);
                registry.add("eventosfisi.sftp.username", () -> SFTP_USER);
                registry.add("eventosfisi.sftp.password", () -> SFTP_PASSWORD);
            };
        }
    }
}
