package {{java-package-group}}.config;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

@Configuration
@RequiredArgsConstructor
public class Swagger2Config {

    private final ResourceLoader resourceLoader;

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                    .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
            }

            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("swagger-ui.html")
                    .addResourceLocations("classpath:/META-INF/resources/");

                registry.addResourceHandler("/webjars/**")
                    .addResourceLocations("classpath:/META-INF/resources/webjars/");
            }
        };
    }

    @RestController
    class SwaggerApiDocumentationController {
        @GetMapping(value = "/v2/api-docs", produces = APPLICATION_JSON_VALUE)
        public String getDocumentation() throws IOException {
            Resource swagger = resourceLoader.getResource("classpath:/swagger.json");

            try (BufferedReader br = new BufferedReader(new InputStreamReader(swagger.getInputStream()))) {
                return br.lines().collect(Collectors.joining(System.lineSeparator()));
            } catch (FileNotFoundException exception) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "swagger.json is not present - remember to run 'maven compile'");
            }
        }
    }
}