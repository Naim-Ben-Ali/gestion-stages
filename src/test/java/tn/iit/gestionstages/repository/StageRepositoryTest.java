package tn.iit.gestionstages.repository;

import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.dto.statistiques.CompteParLibelle;
import tn.iit.gestionstages.dto.statistiques.CompteParStatut;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de persistance : base H2 en mémoire, chaque test est annulé (rollback) à la fin.
 * Vérifie les requêtes personnalisées, les contraintes d'unicité et la cascade.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class StageRepositoryTest {

    @Autowired private TestEntityManager em;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EtapeStageRepository etapeRepository;

    private Etudiant amine;
    private Etudiant yasmine;
    private Etudiant ines;
    private Enseignant sami;
    private Entreprise sfaxSoft;
    private Stage stageAmine;

    @BeforeEach
    void setUp() {
        sfaxSoft = em.persist(entreprise("SfaxSoft"));
        Entreprise cyber = em.persist(entreprise("CyberShield"));
        sami = em.persist(enseignant("sami@iit.tn"));

        amine = em.persist(etudiant("amine@iit.tn", "M001"));
        yasmine = em.persist(etudiant("yasmine@iit.tn", "M002"));
        ines = em.persist(etudiant("ines@iit.tn", "M003")); // sans stage

        stageAmine = stage(amine, sfaxSoft, StatutStage.EN_COURS);
        stageAmine.setEncadrant(sami);
        stageAmine.ajouterEtape(etape(1, StatutEtape.VALIDEE));
        stageAmine.ajouterEtape(etape(2, StatutEtape.DECLAREE));
        stageAmine.ajouterEtape(etape(3, StatutEtape.A_FAIRE));
        em.persist(stageAmine);

        em.persist(stage(yasmine, cyber, StatutStage.AFFECTE)); // sans encadrant
        em.flush();
        em.clear();
    }

    @Test
    @DisplayName("Un étudiant avec un stage EN_COURS a bien un stage actif")
    void detecteStageActif() {
        assertTrue(stageRepository.existsByEtudiantIdAndStatutIn(amine.getId(), StatutStage.actifs()));
        assertFalse(stageRepository.existsByEtudiantIdAndStatutIn(ines.getId(), StatutStage.actifs()));
    }

    @Test
    @DisplayName("Seuls les étudiants sans stage actif sont proposés")
    void etudiantsSansStageActif() {
        List<Etudiant> resultat = etudiantRepository.findSansStageDansStatuts(StatutStage.actifs());
        assertEquals(1, resultat.size());
        assertEquals("M003", resultat.get(0).getMatricule());
    }

    @Test
    @DisplayName("Un enseignant retrouve les étudiants qu'il encadre")
    void etudiantsDeLEncadrant() {
        List<Etudiant> resultat = etudiantRepository.findByEncadrantId(sami.getId());
        assertEquals(1, resultat.size());
        assertEquals(amine.getId(), resultat.get(0).getId());
    }

    @Test
    @DisplayName("Les stages sans encadrant sont listés")
    void stagesSansEncadrant() {
        List<Stage> resultat = stageRepository.findByEncadrantIsNullOrderByDateDebutAsc();
        assertEquals(1, resultat.size());
        assertEquals(yasmine.getId(), resultat.get(0).getEtudiant().getId());
        assertEquals(1, stageRepository.countByEncadrantIsNull());
    }

    @Test
    @DisplayName("Statistiques : regroupement par statut et par entreprise")
    void statistiques() {
        List<CompteParStatut> parStatut = stageRepository.compterParStatut();
        assertEquals(2, parStatut.size());
        assertTrue(parStatut.contains(new CompteParStatut(StatutStage.EN_COURS, 1L)));
        assertTrue(parStatut.contains(new CompteParStatut(StatutStage.AFFECTE, 1L)));

        List<CompteParLibelle> parEntreprise = stageRepository.compterParEntreprise();
        assertEquals(2, parEntreprise.size());

        List<CompteParLibelle> parEncadrant = stageRepository.compterParEncadrant();
        assertEquals(List.of(new CompteParLibelle("Prénom Nom", 1L)), parEncadrant);
    }

    @Test
    @DisplayName("Une étape précédente non validée est détectée")
    void etapesPrecedentes() {
        Long stageId = stageAmine.getId();
        // avant l'étape 2 : seule l'étape 1, validée
        assertFalse(etapeRepository.existsByStageIdAndOrdreLessThanAndStatutNot(stageId, 2, StatutEtape.VALIDEE));
        // avant l'étape 4 : l'étape 2 n'est pas validée
        assertTrue(etapeRepository.existsByStageIdAndOrdreLessThanAndStatutNot(stageId, 4, StatutEtape.VALIDEE));
    }

    @Test
    @DisplayName("L'encadrant voit les étapes déclarées à valider")
    void etapesAValider() {
        List<EtapeStage> aValider = etapeRepository.findByEncadrantIdAndStatut(sami.getId(), StatutEtape.DECLAREE);
        assertEquals(1, aValider.size());
        assertEquals(2, aValider.get(0).getOrdre());
    }

    @Test
    @DisplayName("Supprimer un stage supprime ses étapes (cascade + orphanRemoval)")
    void cascadeSuppression() {
        Long stageId = stageAmine.getId();
        assertEquals(3, etapeRepository.countByStageId(stageId));

        stageRepository.delete(stageRepository.findById(stageId).orElseThrow());
        em.flush();

        assertEquals(0, etapeRepository.countByStageId(stageId));
    }

    @Test
    @DisplayName("Le matricule est unique en base")
    void matriculeUnique() {
        Etudiant doublon = etudiant("autre@iit.tn", "M001");
        assertThrows(PersistenceException.class, () -> em.persistAndFlush(doublon));
    }

    @Test
    @DisplayName("L'email est unique pour tous les utilisateurs (table unique SINGLE_TABLE)")
    void emailUniqueEntreRoles() {
        Enseignant memeEmail = enseignant("amine@iit.tn");
        assertThrows(PersistenceException.class, () -> em.persistAndFlush(memeEmail));
    }

    // ---------------- Fabriques ----------------

    private static Entreprise entreprise(String nom) {
        Entreprise e = new Entreprise();
        e.setNom(nom);
        return e;
    }

    private static Enseignant enseignant(String email) {
        Enseignant e = new Enseignant();
        e.setNom("Nom");
        e.setPrenom("Prénom");
        e.setEmail(email);
        e.setMotDePasse("{bcrypt}hash");
        return e;
    }

    private static Etudiant etudiant(String email, String matricule) {
        Etudiant e = new Etudiant();
        e.setNom("Nom");
        e.setPrenom("Prénom");
        e.setEmail(email);
        e.setMotDePasse("{bcrypt}hash");
        e.setMatricule(matricule);
        return e;
    }

    private static Stage stage(Etudiant etudiant, Entreprise entreprise, StatutStage statut) {
        Stage s = new Stage();
        s.setSujet("Sujet");
        s.setDateDebut(LocalDate.now().minusWeeks(2));
        s.setDateFin(LocalDate.now().plusWeeks(10));
        s.setStatut(statut);
        s.setEtudiant(etudiant);
        s.setEntreprise(entreprise);
        return s;
    }

    private static EtapeStage etape(int ordre, StatutEtape statut) {
        EtapeStage e = new EtapeStage();
        e.setOrdre(ordre);
        e.setTitre("Étape " + ordre);
        e.setStatut(statut);
        return e;
    }
}
