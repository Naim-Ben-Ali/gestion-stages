package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Livrable;

import java.util.List;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);

    List<Livrable> findByEtapeIdOrderByDateDepotDesc(Long etapeId);

    long countByStageId(Long stageId);
}
