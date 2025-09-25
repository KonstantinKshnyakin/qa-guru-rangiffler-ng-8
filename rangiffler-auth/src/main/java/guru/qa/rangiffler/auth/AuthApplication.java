package guru.qa.rangiffler.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import guru.qa.rangiffler.auth.service.PropertiesLogger;

@Slf4j
@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(AuthApplication.class);
        springApplication.addListeners(new PropertiesLogger());
        springApplication.run(args);
    }
}
