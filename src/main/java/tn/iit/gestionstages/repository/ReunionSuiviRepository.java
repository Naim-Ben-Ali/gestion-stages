package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.ReunionSuivi;

import java.time.LocalDateTime;
import java.util.List;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    List<ReunionSuivi> findByStageIdOrderByDateReunionDesc(Long stageId);

    /** Prochaines réunions d'un encadrant (tous ses stages confondus). */
    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    @Query("""
            SELECT r FROM ReunionSuivi r
            WHERE r.stage.encadrant.id = :enseignantId AND r.dateReunion >= :depuis
            ORDER BY r.dateReunion ASC
            """)
    List<ReunionSuivi> findProchainesByEncadrant(@Param("enseignantId") Long enseignantId,
                                                 @Param("depuis") LocalDateTime depuis);

    /** Prochaines réunions d'un étudiant. */
    @Query("""
            SELECT r FROM ReunionSuivi r
            WHERE r.stage.etudiant.id = :etudiantId AND r.dateReunion >= :depuis
            ORDER BY r.dateReunion ASC
            """)
    List<ReunionSuivi> findProchainesByEtudiant(@Param("etudiantId") Long etudiantId,
                                                @Param("depuis") LocalDateTime depuis);
}
