package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Enseignant;

import java.util.List;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    List<Enseignant> findByDepartementOrderByNomAsc(String departement);

    /** Enseignants actifs : seuls eux peuvent recevoir de nouveaux stages à encadrer. */
    List<Enseignant> findByActifTrueOrderByNomAsc();

    @Query("""
            SELECT e FROM Enseignant e
            WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.prenom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.departement) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom, e.prenom
            """)
    List<Enseignant> rechercher(@Param("motCle") String motCle);
}
