package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EnseignantService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final StageRepository stageRepository;
    private final CompteHelper compteHelper;

    @Override
    public List<Enseignant> findAll() {
        return enseignantRepository.findAll(Sort.by("nom", "prenom"));
    }

    @Override
    public List<Enseignant> findActifs() {
        return enseignantRepository.findByActifTrueOrderByNomAsc();
    }

    @Override
    public Enseignant findById(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    public List<Enseignant> rechercher(String motCle) {
        return CompteHelper.estVide(motCle) ? findAll() : enseignantRepository.rechercher(motCle.trim());
    }

    @Override
    @Transactional
    public Enseignant creer(Enseignant enseignant, String motDePasseEnClair) {
        compteHelper.verifierEmailDisponible(enseignant.getEmail(), null);

        enseignant.setId(null);
        enseignant.setEmail(compteHelper.normaliserEmail(enseignant.getEmail()));
        enseignant.setMotDePasse(compteHelper.encoderMotDePasse(motDePasseEnClair));
        enseignant.setActif(true);
        return enseignantRepository.save(enseignant);
    }

    @Override
    @Transactional
    public Enseignant modifier(Long id, Enseignant donnees) {
        Enseignant enseignant = findById(id);
        compteHelper.verifierEmailDisponible(donnees.getEmail(), id);

        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(compteHelper.normaliserEmail(donnees.getEmail()));
        enseignant.setTelephone(donnees.getTelephone());
        enseignant.setGrade(donnees.getGrade());
        enseignant.setDepartement(donnees.getDepartement());
        return enseignant;
    }

    @Override
    @Transactional
    public void changerStatutCompte(Long id, boolean actif) {
        Enseignant enseignant = findById(id);
        if (!actif && stageRepository.existsByEncadrantIdAndStatutIn(id, StatutStage.actifs())) {
            throw new BusinessRuleException(
                    "Cet enseignant encadre des stages en cours : réaffectez-les avant de désactiver son compte");
        }
        enseignant.setActif(actif);
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Enseignant enseignant = findById(id);
        if (stageRepository.existsByEncadrantId(id)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer un enseignant qui encadre des stages : désactivez plutôt son compte");
        }
        enseignantRepository.delete(enseignant);
    }
}
