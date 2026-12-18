package demo.reactive;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/** Functional endpoint style, alternative to annotated controllers. */
@Configuration
public class FunctionalRoutes {

    @Bean
    RouterFunction<ServerResponse> hello() {
        return RouterFunctions.route()
                .GET("/fn/hello", req -> ServerResponse.ok().bodyValue("hello from functional endpoint"))
                .build();
    }
}
