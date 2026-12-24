package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.Size;

/** Commentaire de validation (facultatif) ou motif de rejet (obligatoire : vérifié par le service). */
public record CommentaireRequest(
        @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
        String commentaire
) {
}
