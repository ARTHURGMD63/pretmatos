package fr.lafabrique.pretmatos.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmpruntRequest(
        @NotNull(message = "materielId est obligatoire") Long materielId,
        @NotBlank(message = "emprunteur est obligatoire")
        @Size(max = 80, message = "emprunteur : 80 caractères au plus") String emprunteur,
        @NotNull(message = "dateEmprunt est obligatoire") LocalDate dateEmprunt,
        @NotNull(message = "dateRetourPrevue est obligatoire") LocalDate dateRetourPrevue) {
}