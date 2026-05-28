package com.backend.irire;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class DatabaseTriggerInitializer {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseTriggerInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initTriggers() {
        String functionSql = """
            CREATE OR REPLACE FUNCTION expire_token() RETURNS trigger AS $$
            BEGIN
                IF (NEW.purchased_date + (NEW.token_value_days * INTERVAL '1 day')) <= now() THEN
                    NEW.token_status := 'EXPIRED';
                END IF;
                RETURN NEW;
            END;
            $$ LANGUAGE plpgsql;
        """;

        String triggerSql = """
            DO $$
            BEGIN
                IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'token_expiration_before_update') THEN
                    CREATE TRIGGER token_expiration_before_update
                    BEFORE UPDATE ON purchased_tokens
                    FOR EACH ROW EXECUTE FUNCTION expire_token();
                END IF;
            END
            $$;
        """;

        try {
            jdbcTemplate.execute(functionSql);
            jdbcTemplate.execute(triggerSql);
            System.out.println("Database triggers initialized successfully.");
        } catch (Exception e) {
            System.err.println("Failed to initialize database triggers: " + e.getMessage());
        }
    }
}
