package com.example.docker_compose_container_example;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
public class DockerComposeContainerExampleApplicationTests {

    @Test
    void testMongoAndPostgresServicesAreRunning() throws Exception {
        try (DockerComposeContainer<?> compose = new DockerComposeContainer<>(
                new File("docker-compose.yml"))) {
            compose.withExposedService("mongo", 27017)
                   .withExposedService("postgres", 5432);
            compose.start();

            // MongoDB connectivity check
            String mongoHost = compose.getServiceHost("mongo", 27017);
            Integer mongoPort = compose.getServicePort("mongo", 27017);
            String mongoUri = "mongodb://" + mongoHost + ":" + mongoPort;
            try (MongoClient client = MongoClients.create(mongoUri)) {
                boolean isConnected = client.listDatabaseNames().first() != null;
                assertTrue(isConnected, "MongoDB should be accessible via DockerComposeContainer");
            }

            // PostgreSQL connectivity check
            String pgHost = compose.getServiceHost("postgres", 5432);
            Integer pgPort = compose.getServicePort("postgres", 5432);
            String pgUrl = "jdbc:postgresql://" + pgHost + ":" + pgPort + "/testdb";
            String pgUser = "testuser";
            String pgPass = "testpass";
            try (Connection conn = DriverManager.getConnection(pgUrl, pgUser, pgPass)) {
                assertTrue(conn.isValid(2), "PostgreSQL should be accessible via DockerComposeContainer");
            }
        }
    }
}
