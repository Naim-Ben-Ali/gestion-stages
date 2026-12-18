package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.enums.TypeObservation;

import java.util.List;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    @EntityGraph(attributePaths = {"auteur"})
    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

    @EntityGraph(attributePaths = {"auteur"})
    List<Observation> findByStageIdAndTypeOrderByDateCreationDesc(Long stageId, TypeObservation type);

    List<Observation> findByReunionId(Long reunionId);

    long countByStageId(Long stageId);
}
