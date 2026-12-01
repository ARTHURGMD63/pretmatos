package fr.lafabrique.pretmatos.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.lafabrique.pretmatos.domaine.ConflitException;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.IntrouvableException;
import fr.lafabrique.pretmatos.domaine.RegleMetierException;
import fr.lafabrique.pretmatos.service.MaterielAvecEmprunt;
import fr.lafabrique.pretmatos.service.PretService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    private final PretService service;

    public EmpruntController(PretService service) {
        this.service = service;
    }

    @GetMapping("/nouveau")
    public String formulaire(@RequestParam(required = false) Long materielId, Model model) {
        EmpruntForm form = new EmpruntForm();
        form.setMaterielId(materielId);
        form.setDateEmprunt(service.aujourdhui());
        model.addAttribute("form", form);
        ajouterListeMateriel(model);
        return "emprunt-form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") EmpruntForm form,
                        BindingResult erreurs, Model model, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            ajouterListeMateriel(model);
            return "emprunt-form";
        }
        try {
            service.emprunter(form.getMaterielId(), form.getEmprunteur(),
                    form.getDateEmprunt(), form.getDateRetourPrevue());
        } catch (IntrouvableException | RegleMetierException | ConflitException e) {
            // R1 à R4 : message en haut du formulaire
            model.addAttribute("erreurGlobale", e.getMessage());
            ajouterListeMateriel(model);
            return "emprunt-form";
        }
        flash.addFlashAttribute("succes", "Emprunt enregistré.");
        return "redirect:/materiels";
    }

    @PostMapping("/{id}/retour")
    public String rendre(@PathVariable Long id, RedirectAttributes flash) {
        try {
            service.rendre(id);
            flash.addFlashAttribute("succes", "Retour enregistré.");
        } catch (IntrouvableException | RegleMetierException e) {
            flash.addFlashAttribute("erreur", e.getMessage());   // R5
        }
        return "redirect:/materiels";
    }

    @GetMapping("/retards")
    public String retards(Model model) {
        LocalDate aujourdhui = service.aujourdhui();
        List<LigneRetard> lignes = service.retards().stream()
                .map(e -> new LigneRetard(e, e.joursDeRetard(aujourdhui)))
                .toList();
        model.addAttribute("retards", lignes);
        return "retards";
    }

    private void ajouterListeMateriel(Model model) {
        model.addAttribute("materiels",
                service.lister(null).stream().map(MaterielAvecEmprunt::materiel).toList());
    }

    public record LigneRetard(Emprunt emprunt, long jours) {
    }
}