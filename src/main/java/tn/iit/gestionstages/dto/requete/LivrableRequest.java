package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Livrable;

/** On dépose un lien, pas un fichier. etapeId est facultatif et n'est lu qu'à la création. */
public record LivrableRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @NotBlank(message = "Le lien est obligatoire")
        @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
        @Pattern(regexp = "^\\s*https?://\\S+\\s*$", message = "Le lien doit commencer par http:// ou https://")
        String lien,

        @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
        String description,

        Long etapeId
) {
    public Livrable versEntite() {
        Livrable livrable = new Livrable();
        livrable.setTitre(titre.trim());
        livrable.setLien(lien.trim());
        livrable.setDescription(Champs.nullSiVide(description));
        return livrable;
    }
}
