package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.enums.StatutEtape;

import java.util.List;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {

    List<EtapeStage> findByStageIdOrderByOrdreAsc(Long stageId);

    boolean existsByStageIdAndOrdre(Long stageId, Integer ordre);

    boolean existsByStageIdAndOrdreAndIdNot(Long stageId, Integer ordre, Long id);

    long countByStageId(Long stageId);

    long countByStageIdAndStatutNot(Long stageId, StatutEtape statut);

    /** Existe-t-il une étape précédente (ordre inférieur) pas encore validée ? */
    boolean existsByStageIdAndOrdreLessThanAndStatutNot(Long stageId, Integer ordre, StatutEtape statut);

    /** Étapes déclarées par les étudiants et en attente de validation par cet encadrant. */
    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    @Query("""
            SELECT e FROM EtapeStage e
            WHERE e.stage.encadrant.id = :enseignantId AND e.statut = :statut
            ORDER BY e.dateEcheance ASC
            """)
    List<EtapeStage> findByEncadrantIdAndStatut(@Param("enseignantId") Long enseignantId,
                                                @Param("statut") StatutEtape statut);

    long countByStatut(StatutEtape statut);

    /** Avancement moyen de toutes les étapes (null s'il n'y a aucune étape). */
    @Query("SELECT AVG(e.avancement) FROM EtapeStage e")
    Double moyenneAvancement();
}
