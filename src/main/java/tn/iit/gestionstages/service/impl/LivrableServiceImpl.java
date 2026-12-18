package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LivrableServiceImpl implements LivrableService {

    private static final Pattern URL_HTTP = Pattern.compile("^https?://\\S+$", Pattern.CASE_INSENSITIVE);

    private final LivrableRepository livrableRepository;
    private final EtapeStageRepository etapeRepository;
    private final StageService stageService;

    @Override
    public List<Livrable> findByStage(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    @Override
    public Livrable findById(Long id) {
        return livrableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", id));
    }

    @Override
    @Transactional
    public Livrable deposer(Long stageId, Livrable livrable, Long etudiantId, Long etapeId) {
        Stage stage = stageService.verifierEtudiant(stageId, etudiantId);
        verifierStageOuvert(stage);
        verifierChamps(livrable);

        EtapeStage etape = null;
        if (etapeId != null) {
            etape = etapeRepository.findById(etapeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
            if (!Objects.equals(etape.getStage().getId(), stageId)) {
                throw new BusinessRuleException("Cette étape n'appartient pas à ce stage");
            }
        }

        livrable.setId(null);
        livrable.setLien(livrable.getLien().trim());
        livrable.setEtape(etape);
        stage.ajouterLivrable(livrable);
        return livrableRepository.save(livrable);
    }

    @Override
    @Transactional
    public Livrable modifier(Long livrableId, Livrable donnees, Long etudiantId) {
        Livrable livrable = findById(livrableId);
        Stage stage = stageService.verifierEtudiant(livrable.getStage().getId(), etudiantId);
        verifierStageOuvert(stage);
        verifierChamps(donnees);

        livrable.setTitre(donnees.getTitre());
        livrable.setLien(donnees.getLien().trim());
        livrable.setDescription(donnees.getDescription());
        return livrable;
    }

    @Override
    @Transactional
    public void supprimer(Long livrableId, Long etudiantId) {
        Livrable livrable = findById(livrableId);
        Stage stage = stageService.verifierEtudiant(livrable.getStage().getId(), etudiantId);
        verifierStageOuvert(stage);
        livrableRepository.delete(livrable);
    }

    private void verifierStageOuvert(Stage stage) {
        if (stage.getStatut() == StatutStage.VALIDE) {
            throw new BusinessRuleException("Ce stage est validé : les livrables ne peuvent plus être modifiés");
        }
    }

    private void verifierChamps(Livrable livrable) {
        if (livrable.getTitre() == null || livrable.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre du livrable est obligatoire");
        }
        if (livrable.getLien() == null || !URL_HTTP.matcher(livrable.getLien().trim()).matches()) {
            throw new BusinessRuleException("Le lien doit être une URL valide commençant par http:// ou https://");
        }
    }
}
