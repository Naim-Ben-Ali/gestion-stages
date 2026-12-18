package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Entreprise;

import java.util.List;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    List<Entreprise> findBySecteurOrderByNomAsc(String secteur);

    @Query("""
            SELECT e FROM Entreprise e
            WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.secteur) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.adresse) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom
            """)
    List<Entreprise> rechercher(@Param("motCle") String motCle);
}
