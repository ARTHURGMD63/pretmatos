package fr.lafabrique.pretmatos.config;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
* Fournit l'horloge de l'application. Le service demande « quelle date est on ? »
*/
@Configuration
public class HorlogeConfig {
@Bean
Clock clock() {
return Clock.systemDefaultZone();
}
}
