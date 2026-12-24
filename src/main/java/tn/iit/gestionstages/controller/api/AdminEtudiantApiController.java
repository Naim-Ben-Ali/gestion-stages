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
import tn.iit.gestionstages.dto.reponse.EtudiantResponse;
import tn.iit.gestionstages.dto.requete.EtudiantRequest;
import tn.iit.gestionstages.dto.requete.StatutCompteRequest;
import tn.iit.gestionstages.service.EtudiantService;

/** API administrateur : gestion des étudiants. Les règles métier sont dans EtudiantService. */
@RestController
@RequestMapping("/api/admin/etudiants")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminEtudiantApiController {

    private final EtudiantService etudiantService;

    /** Liste complète, ou filtrée par le mot-clé q. */
    @GetMapping
    public List<EtudiantResponse> lister(@RequestParam(required = false) String q) {
        return etudiantService.rechercher(q).stream().map(EtudiantResponse::from).toList();
    }

    /** Étudiants sans stage actif : candidats à un nouveau stage. */
    @GetMapping("/sans-stage")
    public List<EtudiantResponse> listerSansStage() {
        return etudiantService.findSansStageActif().stream().map(EtudiantResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EtudiantResponse consulter(@PathVariable Long id) {
        return EtudiantResponse.from(etudiantService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse creer(@Valid @RequestBody EtudiantRequest requete) {
        return EtudiantResponse.from(etudiantService.creer(requete.versEntite(), requete.motDePasse()));
    }

    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest requete) {
        return EtudiantResponse.from(etudiantService.modifier(id, requete.versEntite()));
    }

    /** Active ou désactive le compte. */
    @PatchMapping("/{id}/statut")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerStatut(@PathVariable Long id, @Valid @RequestBody StatutCompteRequest requete) {
        etudiantService.changerStatutCompte(id, requete.actif());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
    }
}
