package com.sangam.plans;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/** Requires Docker (Testcontainers + PostGIS). Run with: ./mvnw verify -Dit.test=PlanConcurrencyIT */
@SpringBootTest(properties = "spring.security.oauth2.resourceserver.jwt.issuer-uri=")
@Testcontainers
class PlanConcurrencyIT {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> pg = new PostgreSQLContainer<>(DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    @Autowired PlanService service;
    @Autowired JdbcClient jdbc;

    private UUID user() {
        return jdbc.sql("INSERT INTO users (external_subject) VALUES (:s) RETURNING id").param("s", UUID.randomUUID().toString()).query(UUID.class).single();
    }

    @Test void concurrentJoinsNeverOverbook() throws Exception {
        UUID organizer = user();
        var req = new PlanDtos.CreatePlan("Death Valley Weekend Escape", "Desert road trip", "road-trips", "Death Valley, CA",
            36.24, -116.82, Instant.now().plus(3, ChronoUnit.DAYS), null, "America/Los_Angeles", 100, 200, "USD", 3, false);
        Plan plan = service.createDraft(organizer, req);
        service.publish(organizer, plan.getId());

        int contenders = 12;
        List<UUID> users = new ArrayList<>();
        for (int i = 0; i < contenders; i++) users.add(user());
        ExecutorService pool = Executors.newFixedThreadPool(contenders);
        AtomicInteger ok = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> fs = new ArrayList<>();
        for (UUID u : users) fs.add(pool.submit(() -> { start.await(); try { service.requestToJoin(u, plan.getId(), null); ok.incrementAndGet(); } catch (Exception ignored) {} return null; }));
        start.countDown();
        for (Future<?> f : fs) f.get(30, TimeUnit.SECONDS);
        pool.shutdown();

        long seated = jdbc.sql("SELECT count(*) FROM plan_participants WHERE plan_id=:p").param("p", plan.getId()).query(Long.class).single();
        assertEquals(3, seated, "organizer + 2 members fill max_group_size=3");
    }
}
