package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StageServiceImpl implements StageService {

    /** Seules transitions autorisées : on avance d'un cran à la fois. */
    private static final Map<StatutStage, StatutStage> STATUT_SUIVANT = Map.of(
            StatutStage.AFFECTE, StatutStage.EN_COURS,
            StatutStage.EN_COURS, StatutStage.TERMINE,
            StatutStage.TERMINE, StatutStage.VALIDE);

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtapeStageRepository etapeRepository;

    // =========================== Consultation ===========================

    @Override
    public List<Stage> findAll() {
        return stageRepository.findAllAvecDetails();
    }

    @Override
    public Stage findById(Long id) {
        return stageRepository.findByIdAvecDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    @Override
    public List<Stage> findByStatut(StatutStage statut) {
        return stageRepository.findByStatutOrderByDateDebutDesc(statut);
    }

    @Override
    public List<Stage> findByEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
    }

    @Override
    public List<Stage> findByEncadrant(Long enseignantId) {
        return stageRepository.findByEncadrantIdOrderByDateDebutDesc(enseignantId);
    }

    @Override
    public List<Stage> findByEntreprise(Long entrepriseId) {
        return stageRepository.findByEntrepriseIdOrderByDateDebutDesc(entrepriseId);
    }

    @Override
    public List<Stage> findSansEncadrant() {
        return stageRepository.findByEncadrantIsNullOrderByDateDebutAsc();
    }

    @Override
    public Optional<Stage> findStageActif(Long etudiantId) {
        return stageRepository.findFirstByEtudiantIdAndStatutIn(etudiantId, StatutStage.actifs());
    }

    // =========================== Administration ===========================

    @Override
    @Transactional
    public Stage creer(Stage stage, Long etudiantId, Long entrepriseId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", etudiantId));
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", entrepriseId));

        if (!etudiant.isActif()) {
            throw new BusinessRuleException("Le compte de cet étudiant est désactivé");
        }
        verifierDates(stage.getDateDebut(), stage.getDateFin());
        if (stageRepository.existsByEtudiantIdAndStatutIn(etudiantId, StatutStage.actifs())) {
            throw new BusinessRuleException("Cet étudiant a déjà un stage en cours");
        }

        stage.setId(null);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        stage.setEncadrant(null);
        stage.setStatut(StatutStage.AFFECTE);
        return stageRepository.save(stage);
    }

    @Override
    @Transactional
    public Stage modifier(Long id, Stage donnees, Long entrepriseId) {
        Stage stage = findById(id);
        verifierModifiable(stage);
        verifierDates(donnees.getDateDebut(), donnees.getDateFin());

        stage.setSujet(donnees.getSujet());
        stage.setDescription(donnees.getDescription());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());

        if (entrepriseId != null && !entrepriseId.equals(stage.getEntreprise().getId())) {
            stage.setEntreprise(entrepriseRepository.findById(entrepriseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Entreprise", entrepriseId)));
        }
        return stage;
    }

    @Override
    @Transactional
    public Stage affecterEncadrant(Long stageId, Long enseignantId) {
        Stage stage = findById(stageId);
        verifierModifiable(stage);

        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));
        if (!enseignant.isActif()) {
            throw new BusinessRuleException("Impossible d'affecter un enseignant dont le compte est désactivé");
        }

        stage.setEncadrant(enseignant);
        if (stage.getStatut() == StatutStage.AFFECTE) {
            stage.setStatut(StatutStage.EN_COURS); // le suivi commence dès qu'il y a un encadrant
        }
        return stage;
    }

    @Override
    @Transactional
    public Stage changerStatut(Long stageId, StatutStage nouveauStatut) {
        Stage stage = findById(stageId);
        StatutStage actuel = stage.getStatut();
        if (nouveauStatut == actuel) {
            return stage;
        }
        if (STATUT_SUIVANT.get(actuel) != nouveauStatut) {
            throw new BusinessRuleException("Transition interdite : " + actuel + " → " + nouveauStatut);
        }
        if (nouveauStatut == StatutStage.EN_COURS && stage.getEncadrant() == null) {
            throw new BusinessRuleException("Affectez d'abord un encadrant au stage");
        }
        if (nouveauStatut == StatutStage.VALIDE) {
            if (etapeRepository.countByStageId(stageId) == 0) {
                throw new BusinessRuleException("Un stage sans étape ne peut pas être validé");
            }
            if (etapeRepository.countByStageIdAndStatutNot(stageId, StatutEtape.VALIDEE) > 0) {
                throw new BusinessRuleException("Toutes les étapes doivent être validées avant de valider le stage");
            }
        }
        stage.setStatut(nouveauStatut);
        return stage;
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Stage stage = findById(id);
        if (stage.getStatut() != StatutStage.AFFECTE) {
            throw new BusinessRuleException("Seul un stage qui n'a pas encore démarré peut être supprimé");
        }
        stageRepository.delete(stage); // cascade : étapes, réunions, observations, livrables
    }

    // =========================== Contrôles d'accès ===========================

    @Override
    public Stage verifierEncadrant(Long stageId, Long enseignantId) {
        Stage stage = findById(stageId);
        if (stage.getEncadrant() == null || !Objects.equals(stage.getEncadrant().getId(), enseignantId)) {
            throw new AccessDeniedException("Vous n'êtes pas l'encadrant de ce stage");
        }
        return stage;
    }

    @Override
    public Stage verifierEtudiant(Long stageId, Long etudiantId) {
        Stage stage = findById(stageId);
        if (!Objects.equals(stage.getEtudiant().getId(), etudiantId)) {
            throw new AccessDeniedException("Ce stage ne vous appartient pas");
        }
        return stage;
    }

    // =========================== Règles internes ===========================

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new BusinessRuleException("Les dates de début et de fin sont obligatoires");
        }
        if (!fin.isAfter(debut)) {
            throw new BusinessRuleException("La date de fin doit être postérieure à la date de début");
        }
    }

    private void verifierModifiable(Stage stage) {
        if (stage.getStatut().isCloture()) {
            throw new BusinessRuleException("Ce stage est " + stage.getStatut() + " : il ne peut plus être modifié");
        }
    }
}
