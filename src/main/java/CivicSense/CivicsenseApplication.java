package CivicSense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"CivicSense", "civicsensee"})
@EntityScan(basePackages = "civicsensee.entity")
@EnableJpaRepositories(basePackages = "civicsensee.repository")
public class CivicsenseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CivicsenseApplication.class, args);
    }
}



