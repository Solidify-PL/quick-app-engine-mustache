package {{java-package-group}}.config;

import feign.Client;
import feign.Feign;
import feign.opentracing.TracingClient;
import io.opentracing.Tracer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import {{java-package-group}}.Application;

@Configuration
@EnableFeignClients(basePackageClasses = Application.class)
public class FeignConfiguration {

    @Bean
    @Scope("prototype")
    Client feignClient() {
        return new Client.Default(null, null);
    }

    @Bean
    Feign feignTracked(Tracer tracer, Client client) {
        return Feign.builder()
            .client(new TracingClient(client, tracer))
            .build();
    }
}
