package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Component
public class PreSchemaCleanup implements BeanFactoryPostProcessor, EnvironmentAware {

    private static final Logger logger = LoggerFactory.getLogger(PreSchemaCleanup.class);
    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        String url      = environment.getProperty("spring.datasource.url");
        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");
        String driver   = environment.getProperty("spring.datasource.driver-class-name");

        if (url == null || username == null || password == null) {
            logger.warn("PreSchemaCleanup: datasource properties not available, skipping.");
            return;
        }

        try {
            if (driver != null) Class.forName(driver);
        } catch (ClassNotFoundException e) {
            logger.warn("PreSchemaCleanup: could not load driver {}", driver);
        }

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            // 1. Drop stale FK constraint so Hibernate can recreate it cleanly
            executeSafely(stmt, conn,
                "BEGIN EXECUTE IMMEDIATE 'ALTER TABLE user_roles DROP CONSTRAINT FKHFH9DX7W3UBF1CO1VDEV94G3F'; EXCEPTION WHEN OTHERS THEN NULL; END;",
                "Dropped stale FK constraint");

            // 2. Delete orphaned user_roles rows (causes ORA-02298)
            executeSafely(stmt, conn,
                "DELETE FROM user_roles WHERE user_id NOT IN (SELECT id FROM users)",
                "Cleaned orphaned user_roles rows");

            // 3. Fix NOT NULL columns that may have NULL in existing rows
            executeSafely(stmt, conn,
                "UPDATE users SET initial_balance = 0 WHERE initial_balance IS NULL",
                "Fixed NULL initial_balance");

            executeSafely(stmt, conn,
                "UPDATE users SET is_verified = 0 WHERE is_verified IS NULL",
                "Fixed NULL is_verified");

            // Drop any CHECK constraint on users.role column (old schema may restrict values)
            executeSafely(stmt, conn,
                "BEGIN " +
                "  FOR c IN (SELECT constraint_name FROM user_constraints " +
                "             WHERE table_name='USERS' AND constraint_type='C' " +
                "             AND search_condition LIKE '%ROLE%') LOOP " +
                "    EXECUTE IMMEDIATE 'ALTER TABLE users DROP CONSTRAINT ' || c.constraint_name; " +
                "  END LOOP; " +
                "END;",
                "Dropped CHECK constraints on users.role");

            executeSafely(stmt, conn,
                "UPDATE users SET is_active = 1 WHERE is_active IS NULL",
                "Fixed NULL is_active");

            executeSafely(stmt, conn,
                "UPDATE users SET virtual_balance = 0 WHERE virtual_balance IS NULL",
                "Fixed NULL virtual_balance");

            executeSafely(stmt, conn,
                "UPDATE users SET name = username WHERE name IS NULL",
                "Fixed NULL name");

            executeSafely(stmt, conn,
                "UPDATE users SET password_hash = password WHERE password_hash IS NULL",
                "Fixed NULL password_hash");

            executeSafely(stmt, conn,
                "UPDATE users SET role = 'ROLE_USER' WHERE role IS NULL",
                "Fixed NULL role");

            executeSafely(stmt, conn,
                "UPDATE users SET created_at = SYSTIMESTAMP WHERE created_at IS NULL",
                "Fixed NULL created_at");

        } catch (Exception e) {
            logger.warn("PreSchemaCleanup: connection failed, skipping: {}", e.getMessage());
        }
    }

    private void executeSafely(Statement stmt, Connection conn, String sql, String description) {
        try {
            stmt.execute(sql);
            conn.commit();
            logger.info("PreSchemaCleanup: {}", description);
        } catch (Exception e) {
            logger.debug("PreSchemaCleanup: {} skipped ({})", description, e.getMessage());
            try { conn.rollback(); } catch (Exception ignored) {}
        }
    }
}
