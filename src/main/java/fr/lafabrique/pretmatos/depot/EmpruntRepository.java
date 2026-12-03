package fr.lafabrique.pretmatos.depot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.lafabrique.pretmatos.domaine.Emprunt;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    boolean existsByMaterielIdAndDateRetourIsNull(Long materielId);

    Optional<Emprunt> findByMaterielIdAndDateRetourIsNull(Long materielId);

    /** Tous les emprunts en cours, avec leur matériel chargé (1 seule requête). */
    @Query("select e from Emprunt e join fetch e.materiel where e.dateRetour is null")
    List<Emprunt> findEnCours();

    @Query("select e from Emprunt e join fetch e.materiel where e.id = :id")
    Optional<Emprunt> findAvecMaterielParId(@Param("id") Long id);

    /** Extension 2 : emprunts en retard, le plus en retard d'abord. */
    @Query("""
           select e from Emprunt e join fetch e.materiel
           where e.dateRetour is null and e.dateRetourPrevue < :aujourdhui
           order by e.dateRetourPrevue asc, e.id asc
           """)
    List<Emprunt> findEnRetard(@Param("aujourdhui") LocalDate aujourdhui);

    /** Extension 1 : historique d'un emprunteur, du plus récent au plus ancien. */
    @Query(value = """
                   select e from Emprunt e join fetch e.materiel
                   where e.emprunteur = :emprunteur
                   order by e.dateEmprunt desc, e.id desc
                   """,
           countQuery = "select count(e) from Emprunt e where e.emprunteur = :emprunteur")
    Page<Emprunt> findHistorique(@Param("emprunteur") String emprunteur, Pageable pageable);
}