package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EtapeServiceImpl implements EtapeService {

    private final EtapeStageRepository etapeRepository;
    private final LivrableRepository livrableRepository;
    private final StageService stageService;

    // =========================== Consultation ===========================

    @Override
    public List<EtapeStage> findByStage(Long stageId) {
        return etapeRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeStage findById(Long id) {
        return etapeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", id));
    }

    @Override
    public List<EtapeStage> findAValider(Long enseignantId) {
        return etapeRepository.findByEncadrantIdAndStatut(enseignantId, StatutEtape.DECLAREE);
    }

    // =========================== Encadrant ===========================

    @Override
    @Transactional
    public EtapeStage ajouter(Long stageId, EtapeStage etape, Long enseignantId) {
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        verifierStageModifiable(stage);

        if (etape.getOrdre() == null || etape.getOrdre() < 1) {
            throw new BusinessRuleException("L'ordre de l'étape doit être un entier supérieur ou égal à 1");
        }
        if (etapeRepository.existsByStageIdAndOrdre(stageId, etape.getOrdre())) {
            throw new DuplicateResourceException("Une étape d'ordre " + etape.getOrdre() + " existe déjà pour ce stage");
        }

        etape.setId(null);
        etape.setStatut(StatutEtape.A_FAIRE);
        etape.setAvancement(0);
        etape.setCommentaireEtudiant(null);
        etape.setCommentaireEncadrant(null);
        etape.setDateValidation(null);
        stage.ajouterEtape(etape);
        return etapeRepository.save(etape);
    }

    @Override
    @Transactional
    public EtapeStage modifier(Long etapeId, EtapeStage donnees, Long enseignantId) {
        EtapeStage etape = findById(etapeId);
        Stage stage = stageService.verifierEncadrant(etape.getStage().getId(), enseignantId);
        verifierStageModifiable(stage);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessRuleException("Une étape validée ne peut plus être modifiée");
        }

        Integer nouvelOrdre = donnees.getOrdre();
        if (nouvelOrdre != null && !nouvelOrdre.equals(etape.getOrdre())) {
            if (nouvelOrdre < 1) {
                throw new BusinessRuleException("L'ordre de l'étape doit être supérieur ou égal à 1");
            }
            if (etapeRepository.existsByStageIdAndOrdreAndIdNot(stage.getId(), nouvelOrdre, etapeId)) {
                throw new DuplicateResourceException("Une étape d'ordre " + nouvelOrdre + " existe déjà pour ce stage");
            }
            etape.setOrdre(nouvelOrdre);
        }
        etape.setTitre(donnees.getTitre());
        etape.setDescription(donnees.getDescription());
        etape.setDateEcheance(donnees.getDateEcheance());
        return etape;
    }

    @Override
    @Transactional
    public void supprimer(Long etapeId, Long enseignantId) {
        EtapeStage etape = findById(etapeId);
        stageService.verifierEncadrant(etape.getStage().getId(), enseignantId);
        if (etape.getStatut() != StatutEtape.A_FAIRE) {
            throw new BusinessRuleException("Seule une étape pas encore commencée peut être supprimée");
        }
        // Les livrables rattachés à cette étape restent attachés au stage
        for (Livrable livrable : livrableRepository.findByEtapeIdOrderByDateDepotDesc(etapeId)) {
            livrable.setEtape(null);
        }
        etapeRepository.delete(etape);
    }

    @Override
    @Transactional
    public EtapeStage valider(Long etapeId, Long enseignantId, String commentaire) {
        EtapeStage etape = findById(etapeId);
        Stage stage = stageService.verifierEncadrant(etape.getStage().getId(), enseignantId);
        verifierStageEnCours(stage);

        if (etape.getStatut() != StatutEtape.DECLAREE) {
            throw new BusinessRuleException("Seule une étape déclarée terminée par l'étudiant peut être validée");
        }
        if (etapeRepository.existsByStageIdAndOrdreLessThanAndStatutNot(
                stage.getId(), etape.getOrdre(), StatutEtape.VALIDEE)) {
            throw new BusinessRuleException("Les étapes précédentes doivent être validées d'abord");
        }

        etape.setStatut(StatutEtape.VALIDEE);
        etape.setAvancement(100);
        etape.setDateValidation(LocalDate.now());
        etape.setCommentaireEncadrant(commentaire == null || commentaire.isBlank() ? null : commentaire.trim());
        return etape;
    }

    @Override
    @Transactional
    public EtapeStage rejeter(Long etapeId, Long enseignantId, String motif) {
        EtapeStage etape = findById(etapeId);
        Stage stage = stageService.verifierEncadrant(etape.getStage().getId(), enseignantId);
        verifierStageEnCours(stage);

        if (etape.getStatut() != StatutEtape.DECLAREE) {
            throw new BusinessRuleException("Seule une étape déclarée terminée peut être rejetée");
        }
        if (motif == null || motif.isBlank()) {
            throw new BusinessRuleException("Le motif du rejet est obligatoire");
        }

        etape.setStatut(StatutEtape.REJETEE);
        etape.setCommentaireEncadrant(motif.trim());
        etape.setDateValidation(null);
        return etape;
    }

    // =========================== Étudiant ===========================

    @Override
    @Transactional
    public EtapeStage declarerAvancement(Long etapeId, Long etudiantId, int avancement, String commentaire) {
        EtapeStage etape = findById(etapeId);
        Stage stage = stageService.verifierEtudiant(etape.getStage().getId(), etudiantId);
        verifierStageEnCours(stage);

        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessRuleException("Cette étape est déjà validée");
        }
        if (avancement < 0 || avancement > 100) {
            throw new BusinessRuleException("L'avancement doit être compris entre 0 et 100");
        }

        etape.setAvancement(avancement);
        etape.setCommentaireEtudiant(commentaire);
        if (avancement == 100) {
            etape.setStatut(StatutEtape.DECLAREE);      // terminée → à valider par l'encadrant
        } else if (avancement > 0) {
            etape.setStatut(StatutEtape.EN_COURS);
        } else {
            etape.setStatut(StatutEtape.A_FAIRE);
        }
        return etape;
    }

    // =========================== Règles internes ===========================

    private void verifierStageModifiable(Stage stage) {
        if (stage.getStatut().isCloture()) {
            throw new BusinessRuleException("Ce stage est clôturé : ses étapes ne peuvent plus être modifiées");
        }
    }

    private void verifierStageEnCours(Stage stage) {
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new BusinessRuleException("Le stage doit être en cours (statut actuel : " + stage.getStatut() + ")");
        }
    }
}
