package fr.lafabrique.pretmatos.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.lafabrique.pretmatos.service.PretService;

@RestController
@RequestMapping("/api/materiels")
public class MaterielApiController {

    private final PretService service;

    public MaterielApiController(PretService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaterielResponse> lister(@RequestParam(required = false) Boolean disponible) {
        return service.lister(disponible).stream().map(MaterielResponse::de).toList();
    }

    @GetMapping("/{id}")
    public MaterielResponse trouver(@PathVariable Long id) {
        return MaterielResponse.de(service.trouver(id));
    }
}