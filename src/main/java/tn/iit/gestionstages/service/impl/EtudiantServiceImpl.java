package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EtudiantService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final StageRepository stageRepository;
    private final CompteHelper compteHelper;

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAll(Sort.by("nom", "prenom"));
    }

    @Override
    public Etudiant findById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    @Override
    public List<Etudiant> rechercher(String motCle) {
        return CompteHelper.estVide(motCle) ? findAll() : etudiantRepository.rechercher(motCle.trim());
    }

    @Override
    public List<Etudiant> findSansStageActif() {
        return etudiantRepository.findSansStageDansStatuts(StatutStage.actifs());
    }

    @Override
    public List<Etudiant> findByEncadrant(Long enseignantId) {
        return etudiantRepository.findByEncadrantId(enseignantId);
    }

    @Override
    @Transactional
    public Etudiant creer(Etudiant etudiant, String motDePasseEnClair) {
        compteHelper.verifierEmailDisponible(etudiant.getEmail(), null);
        verifierMatriculeDisponible(etudiant.getMatricule(), null);

        etudiant.setId(null);
        etudiant.setEmail(compteHelper.normaliserEmail(etudiant.getEmail()));
        etudiant.setMatricule(etudiant.getMatricule().trim());
        etudiant.setMotDePasse(compteHelper.encoderMotDePasse(motDePasseEnClair));
        etudiant.setActif(true);
        return etudiantRepository.save(etudiant);
    }

    @Override
    @Transactional
    public Etudiant modifier(Long id, Etudiant donnees) {
        Etudiant etudiant = findById(id);
        compteHelper.verifierEmailDisponible(donnees.getEmail(), id);
        verifierMatriculeDisponible(donnees.getMatricule(), id);

        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(compteHelper.normaliserEmail(donnees.getEmail()));
        etudiant.setTelephone(donnees.getTelephone());
        etudiant.setMatricule(donnees.getMatricule().trim());
        etudiant.setFiliere(donnees.getFiliere());
        etudiant.setNiveau(donnees.getNiveau());
        return etudiant; // entité managée : UPDATE automatique au commit (dirty checking)
    }

    @Override
    @Transactional
    public void changerStatutCompte(Long id, boolean actif) {
        findById(id).setActif(actif);
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Etudiant etudiant = findById(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer un étudiant qui a des stages : désactivez plutôt son compte");
        }
        etudiantRepository.delete(etudiant);
    }

    private void verifierMatriculeDisponible(String matricule, Long idExclu) {
        if (matricule == null || matricule.isBlank()) {
            throw new BusinessRuleException("Le matricule est obligatoire");
        }
        String m = matricule.trim();
        boolean pris = (idExclu == null)
                ? etudiantRepository.existsByMatricule(m)
                : etudiantRepository.existsByMatriculeAndIdNot(m, idExclu);
        if (pris) {
            throw new DuplicateResourceException("Le matricule " + m + " est déjà utilisé");
        }
    }
}
