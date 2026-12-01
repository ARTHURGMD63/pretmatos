package fr.lafabrique.pretmatos.api;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.service.PretService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/emprunts")
public class EmpruntApiController {

    private final PretService service;

    public EmpruntApiController(PretService service) {
        this.service = service;
    }

    // 201 + Location
    @PostMapping
    public ResponseEntity<EmpruntResponse> emprunter(@Valid @RequestBody EmpruntRequest requete) {
        Emprunt emprunt = service.emprunter(requete.materielId(), requete.emprunteur(),
                requete.dateEmprunt(), requete.dateRetourPrevue());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(emprunt.getId()).toUri();
        return ResponseEntity.created(location).body(EmpruntResponse.de(emprunt));
    }

    @PostMapping("/{id}/retour")
    public EmpruntResponse rendre(@PathVariable Long id) {
        return EmpruntResponse.de(service.rendre(id));
    }

    // Extension 2
    @GetMapping("/retards")
    public List<RetardResponse> retards() {
        LocalDate aujourdhui = service.aujourdhui();
        return service.retards().stream().map(e -> RetardResponse.de(e, aujourdhui)).toList();
    }

    // Extension 1
    @GetMapping
    public PagedModel<EmpruntResponse> historique(
            @RequestParam String emprunteur,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return new PagedModel<>(service.historique(emprunteur, page, size).map(EmpruntResponse::de));
    }
}