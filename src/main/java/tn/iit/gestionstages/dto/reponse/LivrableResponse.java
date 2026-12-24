package tn.iit.gestionstages.dto.reponse;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.Livrable;

public record LivrableResponse(
        Long id,
        String titre,
        String lien,
        String description,
        LocalDateTime dateDepot,
        Long etapeId,
        String etape
) {
    public static LivrableResponse from(Livrable l) {
        return new LivrableResponse(l.getId(), l.getTitre(), l.getLien(), l.getDescription(), l.getDateDepot(),
                l.getEtape() == null ? null : l.getEtape().getId(),
                l.getEtape() == null ? null : l.getEtape().getTitre());
    }
}
