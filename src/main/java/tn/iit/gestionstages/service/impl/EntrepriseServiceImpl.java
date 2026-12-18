package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EntrepriseService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    @Override
    public List<Entreprise> findAll() {
        return entrepriseRepository.findAll(Sort.by("nom"));
    }

    @Override
    public Entreprise findById(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    @Override
    public List<Entreprise> rechercher(String motCle) {
        return CompteHelper.estVide(motCle) ? findAll() : entrepriseRepository.rechercher(motCle.trim());
    }

    @Override
    @Transactional
    public Entreprise creer(Entreprise entreprise) {
        verifierNomDisponible(entreprise.getNom(), null);
        entreprise.setId(null);
        entreprise.setNom(entreprise.getNom().trim());
        return entrepriseRepository.save(entreprise);
    }

    @Override
    @Transactional
    public Entreprise modifier(Long id, Entreprise donnees) {
        Entreprise entreprise = findById(id);
        verifierNomDisponible(donnees.getNom(), id);

        entreprise.setNom(donnees.getNom().trim());
        entreprise.setSecteur(donnees.getSecteur());
        entreprise.setAdresse(donnees.getAdresse());
        entreprise.setEmailContact(donnees.getEmailContact());
        entreprise.setTelephone(donnees.getTelephone());
        entreprise.setTuteurEntreprise(donnees.getTuteurEntreprise());
        return entreprise;
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Entreprise entreprise = findById(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new BusinessRuleException("Impossible de supprimer une entreprise qui accueille des stages");
        }
        entrepriseRepository.delete(entreprise);
    }

    private void verifierNomDisponible(String nom, Long idExclu) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessRuleException("Le nom de l'entreprise est obligatoire");
        }
        boolean pris = (idExclu == null)
                ? entrepriseRepository.existsByNomIgnoreCase(nom.trim())
                : entrepriseRepository.existsByNomIgnoreCaseAndIdNot(nom.trim(), idExclu);
        if (pris) {
            throw new DuplicateResourceException("Une entreprise nommée « " + nom.trim() + " » existe déjà");
        }
    }
}
