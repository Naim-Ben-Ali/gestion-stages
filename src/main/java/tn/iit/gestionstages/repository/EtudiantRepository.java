package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.enums.StatutStage;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    List<Etudiant> findByFiliereOrderByNomAsc(String filiere);

    /** Recherche par nom, prénom, email ou matricule (barre de recherche de l'admin). */
    @Query("""
            SELECT e FROM Etudiant e
            WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.prenom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.matricule) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom, e.prenom
            """)
    List<Etudiant> rechercher(@Param("motCle") String motCle);

    /** Étudiants qui n'ont aucun stage dans les statuts donnés (ex. : aucun stage actif). */
    @Query("""
            SELECT e FROM Etudiant e
            WHERE NOT EXISTS (
                SELECT s FROM Stage s WHERE s.etudiant = e AND s.statut IN :statuts
            )
            ORDER BY e.nom, e.prenom
            """)
    List<Etudiant> findSansStageDansStatuts(@Param("statuts") Collection<StatutStage> statuts);

    /** "Consulter les étudiants affectés" : étudiants dont un stage est encadré par cet enseignant. */
    @Query("""
            SELECT DISTINCT s.etudiant FROM Stage s
            WHERE s.encadrant.id = :enseignantId
            """)
    List<Etudiant> findByEncadrantId(@Param("enseignantId") Long enseignantId);
}
