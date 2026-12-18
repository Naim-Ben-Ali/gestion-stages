package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.ReunionSuivi;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.TypeObservation;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionSuiviRepository;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final ReunionSuiviRepository reunionRepository;
    private final StageService stageService;

    @Override
    public List<Observation> findByStage(Long stageId) {
        return observationRepository.findByStageIdOrderByDateCreationDesc(stageId);
    }

    @Override
    public List<Observation> findByStageEtType(Long stageId, TypeObservation type) {
        return observationRepository.findByStageIdAndTypeOrderByDateCreationDesc(stageId, type);
    }

    @Override
    public Observation findById(Long id) {
        return observationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", id));
    }

    @Override
    @Transactional
    public Observation ajouter(Long stageId, Observation observation, Long enseignantId, Long reunionId) {
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        verifierContenu(observation.getContenu());

        ReunionSuivi reunion = null;
        if (reunionId != null) {
            reunion = reunionRepository.findById(reunionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Réunion", reunionId));
            if (!Objects.equals(reunion.getStage().getId(), stageId)) {
                throw new BusinessRuleException("Cette réunion n'appartient pas à ce stage");
            }
        }

        observation.setId(null);
        observation.setContenu(observation.getContenu().trim());
        if (observation.getType() == null) {
            observation.setType(TypeObservation.OBSERVATION);
        }
        observation.setAuteur(stage.getEncadrant());
        observation.setReunion(reunion);
        stage.ajouterObservation(observation);
        return observationRepository.save(observation);
    }

    @Override
    @Transactional
    public Observation modifier(Long observationId, Observation donnees, Long enseignantId) {
        Observation observation = findById(observationId);
        verifierAuteur(observation, enseignantId);
        verifierContenu(donnees.getContenu());

        observation.setContenu(donnees.getContenu().trim());
        if (donnees.getType() != null) {
            observation.setType(donnees.getType());
        }
        return observation;
    }

    @Override
    @Transactional
    public void supprimer(Long observationId, Long enseignantId) {
        Observation observation = findById(observationId);
        verifierAuteur(observation, enseignantId);
        observationRepository.delete(observation);
    }

    private void verifierAuteur(Observation observation, Long enseignantId) {
        if (!Objects.equals(observation.getAuteur().getId(), enseignantId)) {
            throw new AccessDeniedException("Seul l'auteur peut modifier ou supprimer cette observation");
        }
    }

    private void verifierContenu(String contenu) {
        if (contenu == null || contenu.isBlank()) {
            throw new BusinessRuleException("Le contenu de l'observation est obligatoire");
        }
    }
}
