package fr.lafabrique.pretmatos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PretmatosApplication {

    public static void main(String[] args) {
        SpringApplication.run(PretmatosApplication.class, args);
    }
}