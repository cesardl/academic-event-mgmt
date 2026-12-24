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
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Runs a test against the whole application and a real PostgreSQL. Each test is rolled back, and
 * all annotated classes share one application context and one container.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = "eventosfisi.upload-dir=" + IntegrationTest.UPLOAD_DIR)
@AutoConfigureMockMvc
@Transactional
@Import(IntegrationTest.PostgresConfiguration.class)
public @interface IntegrationTest {

    String UPLOAD_DIR = "target/test-uploads";

    @TestConfiguration(proxyBeanMethods = false)
    class PostgresConfiguration {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18.7");
        }
    }
}
