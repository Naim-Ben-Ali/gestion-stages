package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.ReunionSuivi;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionSuiviRepository;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReunionServiceImpl implements ReunionService {

    private final ReunionSuiviRepository reunionRepository;
    private final ObservationRepository observationRepository;
    private final StageService stageService;

    @Override
    public List<ReunionSuivi> findByStage(Long stageId) {
        return reunionRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    public ReunionSuivi findById(Long id) {
        return reunionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion", id));
    }

    @Override
    public List<ReunionSuivi> findProchainesParEncadrant(Long enseignantId) {
        return reunionRepository.findProchainesByEncadrant(enseignantId, LocalDateTime.now());
    }

    @Override
    public List<ReunionSuivi> findProchainesParEtudiant(Long etudiantId) {
        return reunionRepository.findProchainesByEtudiant(etudiantId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public ReunionSuivi planifier(Long stageId, ReunionSuivi reunion, Long enseignantId) {
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        if (stage.getStatut() == StatutStage.VALIDE) {
            throw new BusinessRuleException("Ce stage est validé : plus de réunion possible");
        }
        verifierChampsObligatoires(reunion);

        reunion.setId(null);
        stage.ajouterReunion(reunion);
        return reunionRepository.save(reunion);
    }

    @Override
    @Transactional
    public ReunionSuivi modifier(Long reunionId, ReunionSuivi donnees, Long enseignantId) {
        ReunionSuivi reunion = findById(reunionId);
        stageService.verifierEncadrant(reunion.getStage().getId(), enseignantId);
        verifierChampsObligatoires(donnees);

        reunion.setDateReunion(donnees.getDateReunion());
        reunion.setMode(donnees.getMode());
        reunion.setLieu(donnees.getLieu());
        reunion.setOrdreDuJour(donnees.getOrdreDuJour());
        return reunion;
    }

    @Override
    @Transactional
    public ReunionSuivi ajouterCompteRendu(Long reunionId, String compteRendu, Long enseignantId) {
        ReunionSuivi reunion = findById(reunionId);
        stageService.verifierEncadrant(reunion.getStage().getId(), enseignantId);

        if (compteRendu == null || compteRendu.isBlank()) {
            throw new BusinessRuleException("Le compte rendu ne peut pas être vide");
        }
        if (reunion.getDateReunion().isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("La réunion n'a pas encore eu lieu");
        }
        reunion.setCompteRendu(compteRendu.trim());
        return reunion;
    }

    @Override
    @Transactional
    public void supprimer(Long reunionId, Long enseignantId) {
        ReunionSuivi reunion = findById(reunionId);
        stageService.verifierEncadrant(reunion.getStage().getId(), enseignantId);

        if (reunion.getDateReunion().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Une réunion passée fait partie de l'historique du suivi : suppression impossible");
        }
        // Les observations liées à la réunion restent attachées au stage
        for (Observation observation : observationRepository.findByReunionId(reunionId)) {
            observation.setReunion(null);
        }
        reunionRepository.delete(reunion);
    }

    private void verifierChampsObligatoires(ReunionSuivi reunion) {
        if (reunion.getDateReunion() == null) {
            throw new BusinessRuleException("La date de la réunion est obligatoire");
        }
        if (reunion.getMode() == null) {
            throw new BusinessRuleException("Le mode de la réunion (présentiel / en ligne) est obligatoire");
        }
    }
}
