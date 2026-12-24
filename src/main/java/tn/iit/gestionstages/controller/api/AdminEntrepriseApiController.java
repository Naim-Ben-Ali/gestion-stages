package tn.iit.gestionstages.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
import tn.iit.gestionstages.dto.reponse.EntrepriseResponse;
import tn.iit.gestionstages.dto.requete.EntrepriseRequest;
import tn.iit.gestionstages.service.EntrepriseService;

/** API administrateur : gestion des entreprises d'accueil. Les règles métier sont dans EntrepriseService. */
@RestController
@RequestMapping("/api/admin/entreprises")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminEntrepriseApiController {

    private final EntrepriseService entrepriseService;

    /** Liste complète, ou filtrée par le mot-clé q. */
    @GetMapping
    public List<EntrepriseResponse> lister(@RequestParam(required = false) String q) {
        return entrepriseService.rechercher(q).stream().map(EntrepriseResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseResponse consulter(@PathVariable Long id) {
        return EntrepriseResponse.from(entrepriseService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseResponse creer(@Valid @RequestBody EntrepriseRequest requete) {
        return EntrepriseResponse.from(entrepriseService.creer(requete.versEntite()));
    }

    @PutMapping("/{id}")
    public EntrepriseResponse modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest requete) {
        return EntrepriseResponse.from(entrepriseService.modifier(id, requete.versEntite()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
    }
}
