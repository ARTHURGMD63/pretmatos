package fr.lafabrique.pretmatos.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.ConflitException;
import fr.lafabrique.pretmatos.service.PretService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/materiels")
public class MaterielController {

    private final PretService service;

    public MaterielController(PretService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("lignes", service.lister(null));
        return "materiels";
    }

    @GetMapping("/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("form", new MaterielForm());
        model.addAttribute("categories", Categorie.values());
        return "materiel-form";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") MaterielForm form,
                        BindingResult erreurs, Model model, RedirectAttributes flash) {
        model.addAttribute("categories", Categorie.values());
        if (erreurs.hasErrors()) {
            return "materiel-form";
        }
        try {
            service.ajouterMateriel(form.getNom(), form.getNumeroInventaire(), form.getCategorie());
        } catch (ConflitException e) {
            erreurs.rejectValue("numeroInventaire", "doublon", e.getMessage());
            return "materiel-form";
        }
        flash.addFlashAttribute("succes", "Matériel ajouté.");
        return "redirect:/materiels";
    }
}