package com.smu.league.controls.auth.core.config;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class FlywayConfig {

    // ✅ Utilise spring.flyway.* qui existe dans votre application.yml
    @Value("${spring.flyway.url}")
    private String flywayUrl;

    @Value("${spring.flyway.user}")
    private String flywayUser;

    @Value("${spring.flyway.password}")
    private String flywayPassword;

    @Value("${spring.flyway.locations:classpath:db/migration}")
    private String flywayLocations;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${spring.flyway.enabled:true}")
    private boolean flywayEnabled;

    /**
     * DataSource JDBC dédié à Flyway.
     * ⚠️ Ne pas nommer ce bean "dataSource" : en WebFlux+R2DBC,
     * Spring Boot n'a pas de DataSource JDBC auto-configuré, mais si vous
     * en déclarez un, Hikari/DataSourceAutoConfiguration pourrait s'activer
     * et tenter d'initialiser un JPA/JDBC inutile.
     */
    @Bean(name = "flywayDataSource")
    public DataSource flywayDataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setUrl(flywayUrl);
        ds.setUsername(flywayUser);
        ds.setPassword(flywayPassword);
        ds.setDriverClassName("org.postgresql.Driver");
        return ds;
    }

    @Bean
    public Flyway flyway() {
        if (!flywayEnabled) {
            log.info("Flyway is disabled, skipping migrations");
            return null;
        }

        Flyway flyway = Flyway.configure()
                .dataSource(flywayDataSource())
                .locations(flywayLocations)
                .schemas("public")
                .defaultSchema("public")
                .baselineOnMigrate(true)
                .baselineVersion("1")
                .validateOnMigrate(true)
                .outOfOrder(false)
                .cleanDisabled(true)
                .table("flyway_schema_history")
                .load();

        try {
            if ("dev".equals(activeProfile) || "test".equals(activeProfile)) {
                flyway.repair();
                log.info("Flyway repair completed (profile={})", activeProfile);
            }
            flyway.migrate();
            log.info("Flyway migrations executed successfully");
        } catch (Exception e) {
            log.error("Error executing Flyway migrations", e);
            throw e;
        }
        return flyway;
    }
}
