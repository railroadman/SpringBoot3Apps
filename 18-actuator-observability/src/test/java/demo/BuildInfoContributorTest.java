package demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.info.Info;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BuildInfoContributorTest {
    @Test
    @SuppressWarnings("unchecked")
    void contributesRuntimeDetails() {
        Info.Builder builder = new Info.Builder();

        new BuildInfoContributor().contribute(builder);

        Map<String, Object> runtime = (Map<String, Object>) builder.build().getDetails().get("runtime");
        assertThat(runtime).containsEntry("java", System.getProperty("java.version"));
        assertThat(runtime.get("startedAt")).asString().isNotBlank();
    }
}
