package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.dto.statistiques.CompteParStatut;
import tn.iit.gestionstages.dto.statistiques.StatistiquesStages;
import tn.iit.gestionstages.enums.StatutEtape;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StatistiquesService;

import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiquesServiceImpl implements StatistiquesService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EtapeStageRepository etapeRepository;

    @Override
    public StatistiquesStages getStatistiques() {
        // Tous les statuts apparaissent, même à 0 (pratique pour les graphiques)
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, 0L);
        }
        for (CompteParStatut ligne : stageRepository.compterParStatut()) {
            parStatut.put(ligne.statut(), ligne.total());
        }

        long totalEtudiants = etudiantRepository.count();
        long etudiantsSansStage = etudiantRepository.findSansStageDansStatuts(StatutStage.actifs()).size();

        Double moyenne = etapeRepository.moyenneAvancement();
        double avancementMoyen = moyenne == null ? 0.0 : Math.round(moyenne * 10) / 10.0;

        return new StatistiquesStages(
                stageRepository.count(),
                parStatut,
                stageRepository.countByEncadrantIsNull(),
                stageRepository.compterParEntreprise(),
                stageRepository.compterParEncadrant(),
                totalEtudiants,
                etudiantsSansStage,
                enseignantRepository.count(),
                entrepriseRepository.count(),
                etapeRepository.countByStatut(StatutEtape.DECLAREE),
                avancementMoyen);
    }
}
