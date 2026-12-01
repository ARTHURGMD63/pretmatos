package fr.lafabrique.pretmatos.depot;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import fr.lafabrique.pretmatos.domaine.Materiel;


public interface MaterielRepository extends JpaRepository<Materiel, Long> {

    /**Materiel actif et trié par num d'inventaire */
    List<Materiel> findByActifTrueOrderByNumeroInventaire();

    /**un materiel reforme est introuvable id inconnu */
    Optional<Materiel> findByIdAndActifTrue(Long id);

    /**unicié du num inventaire */
    boolean existsByNumeroInventaire(String numeroInventaire);
    
    
}