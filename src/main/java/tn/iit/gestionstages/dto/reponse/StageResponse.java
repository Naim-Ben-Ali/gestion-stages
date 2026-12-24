package tn.iit.gestionstages.dto.reponse;

import java.time.LocalDate;

import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;

/** Informations générales d'un stage (listes et en-tête de la page de détail). */
public record StageResponse(
        Long id,
        String sujet,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutStage statut,
        int avancementGlobal,
        EtudiantResponse etudiant,
        EntrepriseResponse entreprise,
        EnseignantResponse encadrant
) {
    public static StageResponse from(Stage s) {
        return new StageResponse(s.getId(), s.getSujet(), s.getDescription(), s.getDateDebut(), s.getDateFin(),
                s.getStatut(), s.getAvancementGlobal(),
                EtudiantResponse.from(s.getEtudiant()),
                EntrepriseResponse.from(s.getEntreprise()),
                s.getEncadrant() == null ? null : EnseignantResponse.from(s.getEncadrant()));
    }
}
