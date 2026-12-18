package tn.iit.gestionstages.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StageServiceImplTest {

    @Mock private StageRepository stageRepository;
    @Mock private EtudiantRepository etudiantRepository;
    @Mock private EntrepriseRepository entrepriseRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private EtapeStageRepository etapeRepository;

    @InjectMocks private StageServiceImpl service;

    private Etudiant etudiant;
    private Entreprise entreprise;
    private Enseignant enseignant;

    @BeforeEach
    void setUp() {
        etudiant = new Etudiant();
        etudiant.setId(20L);
        entreprise = new Entreprise();
        entreprise.setId(30L);
        enseignant = new Enseignant();
        enseignant.setId(10L);
    }

    // =========================== creer ===========================

    @Test
    @DisplayName("creer : un nouveau stage démarre au statut AFFECTE, sans encadrant")
    void creerOk() {
        when(etudiantRepository.findById(20L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(30L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.existsByEtudiantIdAndStatutIn(20L, StatutStage.actifs())).thenReturn(false);
        when(stageRepository.save(any(Stage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Stage resultat = service.creer(stage(LocalDate.now(), LocalDate.now().plusMonths(3)), 20L, 30L);

        assertEquals(StatutStage.AFFECTE, resultat.getStatut());
        assertSame(etudiant, resultat.getEtudiant());
        assertSame(entreprise, resultat.getEntreprise());
        assertNull(resultat.getEncadrant());
    }

    @Test
    @DisplayName("creer : refusé si la date de fin est avant la date de début")
    void creerRefuseDatesIncoherentes() {
        when(etudiantRepository.findById(20L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(30L)).thenReturn(Optional.of(entreprise));

        assertThrows(BusinessRuleException.class,
                () -> service.creer(stage(LocalDate.now(), LocalDate.now().minusDays(1)), 20L, 30L));
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    @DisplayName("creer : refusé si l'étudiant a déjà un stage actif")
    void creerRefuseSiStageActif() {
        when(etudiantRepository.findById(20L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(30L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.existsByEtudiantIdAndStatutIn(20L, StatutStage.actifs())).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> service.creer(stage(LocalDate.now(), LocalDate.now().plusMonths(3)), 20L, 30L));
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    @DisplayName("creer : refusé si le compte de l'étudiant est désactivé")
    void creerRefuseSiEtudiantInactif() {
        etudiant.setActif(false);
        when(etudiantRepository.findById(20L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(30L)).thenReturn(Optional.of(entreprise));

        assertThrows(BusinessRuleException.class,
                () -> service.creer(stage(LocalDate.now(), LocalDate.now().plusMonths(3)), 20L, 30L));
    }

    // =========================== affecterEncadrant ===========================

    @Test
    @DisplayName("affecterEncadrant : le stage AFFECTE passe EN_COURS")
    void affecterEncadrantDemarreLeStage() {
        Stage stage = stageExistant(StatutStage.AFFECTE);
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(10L)).thenReturn(Optional.of(enseignant));

        Stage resultat = service.affecterEncadrant(1L, 10L);

        assertSame(enseignant, resultat.getEncadrant());
        assertEquals(StatutStage.EN_COURS, resultat.getStatut());
    }

    @Test
    @DisplayName("affecterEncadrant : refusé pour un enseignant désactivé")
    void affecterEncadrantInactif() {
        enseignant.setActif(false);
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.AFFECTE)));
        when(enseignantRepository.findById(10L)).thenReturn(Optional.of(enseignant));

        assertThrows(BusinessRuleException.class, () -> service.affecterEncadrant(1L, 10L));
    }

    @Test
    @DisplayName("affecterEncadrant : refusé sur un stage clôturé")
    void affecterEncadrantStageCloture() {
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.VALIDE)));

        assertThrows(BusinessRuleException.class, () -> service.affecterEncadrant(1L, 10L));
    }

    // =========================== changerStatut ===========================

    @Test
    @DisplayName("changerStatut : on ne peut pas sauter une étape du cycle de vie")
    void transitionInterdite() {
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.EN_COURS)));

        assertThrows(BusinessRuleException.class, () -> service.changerStatut(1L, StatutStage.VALIDE));
    }

    @Test
    @DisplayName("changerStatut : VALIDE refusé tant qu'une étape n'est pas validée")
    void validationRefuseeSiEtapesNonValidees() {
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.TERMINE)));
        when(etapeRepository.countByStageId(1L)).thenReturn(3L);
        when(etapeRepository.countByStageIdAndStatutNot(1L, StatutEtape.VALIDEE)).thenReturn(1L);

        assertThrows(BusinessRuleException.class, () -> service.changerStatut(1L, StatutStage.VALIDE));
    }

    @Test
    @DisplayName("changerStatut : VALIDE accepté quand toutes les étapes sont validées")
    void validationOk() {
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.TERMINE)));
        when(etapeRepository.countByStageId(1L)).thenReturn(3L);
        when(etapeRepository.countByStageIdAndStatutNot(1L, StatutEtape.VALIDEE)).thenReturn(0L);

        assertEquals(StatutStage.VALIDE, service.changerStatut(1L, StatutStage.VALIDE).getStatut());
    }

    // =========================== contrôle d'accès ===========================

    @Test
    @DisplayName("verifierEncadrant : un autre enseignant est refusé")
    void autreEnseignantRefuse() {
        Stage stage = stageExistant(StatutStage.EN_COURS);
        stage.setEncadrant(enseignant);
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stage));

        assertThrows(AccessDeniedException.class, () -> service.verifierEncadrant(1L, 99L));
    }

    @Test
    @DisplayName("verifierEtudiant : un autre étudiant est refusé")
    void autreEtudiantRefuse() {
        when(stageRepository.findByIdAvecDetails(1L)).thenReturn(Optional.of(stageExistant(StatutStage.EN_COURS)));

        assertThrows(AccessDeniedException.class, () -> service.verifierEtudiant(1L, 99L));
    }

    // ---------------- Fabriques ----------------

    private static Stage stage(LocalDate debut, LocalDate fin) {
        Stage s = new Stage();
        s.setSujet("Sujet");
        s.setDateDebut(debut);
        s.setDateFin(fin);
        return s;
    }

    private Stage stageExistant(StatutStage statut) {
        Stage s = stage(LocalDate.now(), LocalDate.now().plusMonths(3));
        s.setId(1L);
        s.setStatut(statut);
        s.setEtudiant(etudiant);
        s.setEntreprise(entreprise);
        return s;
    }
}
