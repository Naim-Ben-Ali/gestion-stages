package tn.iit.gestionstages.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.dto.reponse.EnseignantResponse;
import tn.iit.gestionstages.dto.requete.EnseignantRequest;
import tn.iit.gestionstages.dto.requete.StatutCompteRequest;
import tn.iit.gestionstages.service.EnseignantService;

/** API administrateur : gestion des enseignants. Les règles métier sont dans EnseignantService. */
@RestController
@RequestMapping("/api/admin/enseignants")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminEnseignantApiController {

    private final EnseignantService enseignantService;

    /** Liste complète, ou filtrée par le mot-clé q. */
    @GetMapping
    public List<EnseignantResponse> lister(@RequestParam(required = false) String q) {
        return enseignantService.rechercher(q).stream().map(EnseignantResponse::from).toList();
    }

    /** Enseignants actifs : ceux qu'on peut affecter comme encadrants. */
    @GetMapping("/actifs")
    public List<EnseignantResponse> listerActifs() {
        return enseignantService.findActifs().stream().map(EnseignantResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EnseignantResponse consulter(@PathVariable Long id) {
        return EnseignantResponse.from(enseignantService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantResponse creer(@Valid @RequestBody EnseignantRequest requete) {
        return EnseignantResponse.from(enseignantService.creer(requete.versEntite(), requete.motDePasse()));
    }

    @PutMapping("/{id}")
    public EnseignantResponse modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequest requete) {
        return EnseignantResponse.from(enseignantService.modifier(id, requete.versEntite()));
    }

    /** Active ou désactive le compte. */
    @PatchMapping("/{id}/statut")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerStatut(@PathVariable Long id, @Valid @RequestBody StatutCompteRequest requete) {
        enseignantService.changerStatutCompte(id, requete.actif());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
    }
}
