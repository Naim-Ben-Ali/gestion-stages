package tn.iit.gestionstages.dto.reponse;

import java.time.LocalDate;

import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.enums.StatutEtape;

/** Le sujet du stage et le nom de l'étudiant servent aux listes qui mélangent plusieurs stages. */
public record EtapeResponse(
        Long id,
        Integer ordre,
        String titre,
        String description,
        LocalDate dateEcheance,
        Integer avancement,
        StatutEtape statut,
        String commentaireEtudiant,
        String commentaireEncadrant,
        LocalDate dateValidation,
        Long stageId,
        String stageSujet,
        String etudiant
) {
    public static EtapeResponse from(EtapeStage e) {
        return new EtapeResponse(e.getId(), e.getOrdre(), e.getTitre(), e.getDescription(), e.getDateEcheance(),
                e.getAvancement(), e.getStatut(), e.getCommentaireEtudiant(), e.getCommentaireEncadrant(),
                e.getDateValidation(), e.getStage().getId(), e.getStage().getSujet(),
                e.getStage().getEtudiant().getNomComplet());
    }
}
