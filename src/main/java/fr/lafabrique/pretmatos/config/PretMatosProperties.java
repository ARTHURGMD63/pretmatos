package fr.lafabrique.pretmatos.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
/**
* Lit les propriétés qui commencent par "pretmatos".
* pretmatos.emprunts.duree-max-jours=14 -> emprunts().dureeMaxJours()
*/

@ConfigurationProperties(prefix = "pretmatos")
@Validated
public record PretMatosProperties(@NotNull @Valid Emprunts emprunts) {
    
    public record Emprunts(@Min(1) int dureeMaxJours) {
    }   
}