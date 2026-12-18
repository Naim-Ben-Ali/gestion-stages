package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.dto.statistiques.CompteParLibelle;
import tn.iit.gestionstages.dto.statistiques.CompteParStatut;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @EntityGraph charge l'étudiant, l'entreprise et l'encadrant dans la même requête (JOIN) :
 * évite le problème N+1 quand on affiche une liste de stages.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    @Query("SELECT s FROM Stage s ORDER BY s.dateDebut DESC")
    List<Stage> findAllAvecDetails();

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    @Query("SELECT s FROM Stage s WHERE s.id = :id")
    Optional<Stage> findByIdAvecDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {"entreprise", "encadrant"})
    List<Stage> findByEtudiantIdOrderByDateDebutDesc(Long etudiantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByEncadrantIdOrderByDateDebutDesc(Long enseignantId);

    @EntityGraph(attributePaths = {"etudiant", "encadrant"})
    List<Stage> findByEntrepriseIdOrderByDateDebutDesc(Long entrepriseId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByStatutOrderByDateDebutDesc(StatutStage statut);

    /** Stages en attente d'affectation d'un encadrant. */
    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByEncadrantIsNullOrderByDateDebutAsc();

    /** Le stage actif d'un étudiant (un seul autorisé, règle vérifiée dans le service). */
    Optional<Stage> findFirstByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutStage> statuts);

    boolean existsByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutStage> statuts);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    boolean existsByEncadrantId(Long enseignantId);

    boolean existsByEncadrantIdAndStatutIn(Long enseignantId, Collection<StatutStage> statuts);

    // ------------------------- Statistiques -------------------------

    long countByStatut(StatutStage statut);

    long countByEncadrantIsNull();

    @Query("""
            SELECT new tn.iit.gestionstages.dto.statistiques.CompteParStatut(s.statut, COUNT(s))
            FROM Stage s GROUP BY s.statut
            """)
    List<CompteParStatut> compterParStatut();

    @Query("""
            SELECT new tn.iit.gestionstages.dto.statistiques.CompteParLibelle(s.entreprise.nom, COUNT(s))
            FROM Stage s GROUP BY s.entreprise.nom ORDER BY COUNT(s) DESC
            """)
    List<CompteParLibelle> compterParEntreprise();

    @Query("""
            SELECT new tn.iit.gestionstages.dto.statistiques.CompteParLibelle(
                CONCAT(s.encadrant.prenom, ' ', s.encadrant.nom), COUNT(s))
            FROM Stage s WHERE s.encadrant IS NOT NULL
            GROUP BY s.encadrant.id, s.encadrant.prenom, s.encadrant.nom
            ORDER BY COUNT(s) DESC
            """)
    List<CompteParLibelle> compterParEncadrant();
}
