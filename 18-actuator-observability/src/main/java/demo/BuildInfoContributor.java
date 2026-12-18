package demo;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class BuildInfoContributor implements InfoContributor {
    private final Instant started = Instant.now();

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("runtime", Map.of(
                "java", System.getProperty("java.version"),
                "startedAt", started.toString()));
    }
}
