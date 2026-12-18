package demo;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component("sqlite") // shows up as components.sqlite in /actuator/health
public class SqliteHealthIndicator implements HealthIndicator {
    private final JdbcTemplate jdbc;

    public SqliteHealthIndicator(DataSource ds) {
        this.jdbc = new JdbcTemplate(ds);
    }

    @Override
    public Health health() {
        try {
            Integer one = jdbc.queryForObject("select 1", Integer.class);
            Integer notes = jdbc.queryForObject("select count(*) from note", Integer.class);
            return Health.up().withDetail("select1", one).withDetail("notes", notes).build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
