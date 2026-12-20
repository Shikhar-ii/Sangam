package com.sangam.users;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcClient jdbc;
    public UserRepository(JdbcClient jdbc) { this.jdbc = jdbc; }

    /** Finds the local user for an OIDC subject, creating it on first sight. */
    public UUID resolveOrCreate(String subject, boolean emailVerified) {
        Optional<UUID> existing = jdbc.sql("SELECT id FROM users WHERE external_subject = :s").param("s", subject).query(UUID.class).optional();
        if (existing.isPresent()) return existing.get();
        return jdbc.sql("INSERT INTO users (external_subject, email_verified) VALUES (:s, :e) " +
                        "ON CONFLICT (external_subject) DO UPDATE SET updated_at = now() RETURNING id")
                .param("s", subject).param("e", emailVerified).query(UUID.class).single();
    }

    public boolean isActive(UUID id) {
        return jdbc.sql("SELECT count(*) FROM users WHERE id = :id AND status = 'ACTIVE'").param("id", id).query(Long.class).single() > 0;
    }
}
