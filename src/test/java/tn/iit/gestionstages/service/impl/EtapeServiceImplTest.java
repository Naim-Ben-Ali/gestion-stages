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
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires des règles métier sur les étapes (sans base de données : les repositories sont simulés).
 */
@ExtendWith(MockitoExtension.class)
class EtapeServiceImplTest {

    private static final Long ENCADRANT_ID = 10L;
    private static final Long ETUDIANT_ID = 20L;
    private static final Long STAGE_ID = 1L;
    private static final Long ETAPE_ID = 100L;

    @Mock private EtapeStageRepository etapeRepository;
    @Mock private LivrableRepository livrableRepository;
    @Mock private StageService stageService;

    @InjectMocks private EtapeServiceImpl service;

    private Stage stage;
    private EtapeStage etape;

    @BeforeEach
    void setUp() {
        Enseignant encadrant = new Enseignant();
        encadrant.setId(ENCADRANT_ID);
        Etudiant etudiant = new Etudiant();
        etudiant.setId(ETUDIANT_ID);

        stage = new Stage();
        stage.setId(STAGE_ID);
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEncadrant(encadrant);
        stage.setEtudiant(etudiant);

        etape = new EtapeStage();
        etape.setId(ETAPE_ID);
        etape.setOrdre(2);
        etape.setStage(stage);
        etape.setStatut(StatutEtape.DECLAREE);
        etape.setAvancement(100);
    }

    // =========================== valider ===========================

    @Test
    @DisplayName("valider : une étape déclarée passe VALIDEE à 100 %")
    void validerOk() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);
        when(etapeRepository.existsByStageIdAndOrdreLessThanAndStatutNot(STAGE_ID, 2, StatutEtape.VALIDEE))
                .thenReturn(false);

        EtapeStage resultat = service.valider(ETAPE_ID, ENCADRANT_ID, "  Bien  ");

        assertEquals(StatutEtape.VALIDEE, resultat.getStatut());
        assertEquals(100, resultat.getAvancement());
        assertEquals(LocalDate.now(), resultat.getDateValidation());
        assertEquals("Bien", resultat.getCommentaireEncadrant());
    }

    @Test
    @DisplayName("valider : refusé si l'étape n'a pas été déclarée terminée")
    void validerRefuseSiNonDeclaree() {
        etape.setStatut(StatutEtape.EN_COURS);
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);

        assertThrows(BusinessRuleException.class, () -> service.valider(ETAPE_ID, ENCADRANT_ID, null));
    }

    @Test
    @DisplayName("valider : refusé si une étape précédente n'est pas validée")
    void validerRefuseSiEtapePrecedenteNonValidee() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);
        when(etapeRepository.existsByStageIdAndOrdreLessThanAndStatutNot(STAGE_ID, 2, StatutEtape.VALIDEE))
                .thenReturn(true);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.valider(ETAPE_ID, ENCADRANT_ID, null));
        assertTrue(ex.getMessage().contains("précédentes"));
        assertEquals(StatutEtape.DECLAREE, etape.getStatut()); // rien n'a changé
    }

    @Test
    @DisplayName("valider : refusé si l'enseignant n'est pas l'encadrant du stage")
    void validerRefuseSiPasEncadrant() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, 99L))
                .thenThrow(new AccessDeniedException("Vous n'êtes pas l'encadrant de ce stage"));

        assertThrows(AccessDeniedException.class, () -> service.valider(ETAPE_ID, 99L, null));
    }

    @Test
    @DisplayName("valider : refusé si le stage n'est pas en cours")
    void validerRefuseSiStageNonEnCours() {
        stage.setStatut(StatutStage.TERMINE);
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);

        assertThrows(BusinessRuleException.class, () -> service.valider(ETAPE_ID, ENCADRANT_ID, null));
    }

    // =========================== rejeter ===========================

    @Test
    @DisplayName("rejeter : le motif est obligatoire")
    void rejeterMotifObligatoire() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);

        assertThrows(BusinessRuleException.class, () -> service.rejeter(ETAPE_ID, ENCADRANT_ID, "   "));
    }

    @Test
    @DisplayName("rejeter : l'étape passe REJETEE avec le motif")
    void rejeterOk() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEncadrant(STAGE_ID, ENCADRANT_ID)).thenReturn(stage);

        EtapeStage resultat = service.rejeter(ETAPE_ID, ENCADRANT_ID, "Documentation manquante");

        assertEquals(StatutEtape.REJETEE, resultat.getStatut());
        assertEquals("Documentation manquante", resultat.getCommentaireEncadrant());
    }

    // =========================== declarerAvancement ===========================

    @Test
    @DisplayName("déclarer 100 % : l'étape passe DECLAREE (à valider)")
    void declarerCentPourCent() {
        etape.setStatut(StatutEtape.EN_COURS);
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEtudiant(STAGE_ID, ETUDIANT_ID)).thenReturn(stage);

        EtapeStage resultat = service.declarerAvancement(ETAPE_ID, ETUDIANT_ID, 100, "Terminé");

        assertEquals(StatutEtape.DECLAREE, resultat.getStatut());
        assertEquals("Terminé", resultat.getCommentaireEtudiant());
    }

    @Test
    @DisplayName("déclarer 40 % : l'étape passe EN_COURS, pas encore à valider")
    void declarerAvancementPartiel() {
        etape.setStatut(StatutEtape.A_FAIRE);
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEtudiant(STAGE_ID, ETUDIANT_ID)).thenReturn(stage);

        EtapeStage resultat = service.declarerAvancement(ETAPE_ID, ETUDIANT_ID, 40, null);

        assertEquals(StatutEtape.EN_COURS, resultat.getStatut());
        assertEquals(40, resultat.getAvancement());
    }

    @Test
    @DisplayName("déclarer : avancement hors de 0–100 refusé")
    void declarerHorsBornes() {
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEtudiant(STAGE_ID, ETUDIANT_ID)).thenReturn(stage);

        assertThrows(BusinessRuleException.class,
                () -> service.declarerAvancement(ETAPE_ID, ETUDIANT_ID, 120, null));
    }

    @Test
    @DisplayName("déclarer : impossible sur une étape déjà validée")
    void declarerSurEtapeValidee() {
        etape.setStatut(StatutEtape.VALIDEE);
        when(etapeRepository.findById(ETAPE_ID)).thenReturn(Optional.of(etape));
        when(stageService.verifierEtudiant(STAGE_ID, ETUDIANT_ID)).thenReturn(stage);

        assertThrows(BusinessRuleException.class,
                () -> service.declarerAvancement(ETAPE_ID, ETUDIANT_ID, 50, null));
    }
}
