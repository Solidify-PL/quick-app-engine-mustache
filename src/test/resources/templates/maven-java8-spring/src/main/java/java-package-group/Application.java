package {{java-package-group}};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.continues.handyman.spring.EnableHandymanCommonsCore;

@SpringBootApplication
@EnableHandymanCommonsCore
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
