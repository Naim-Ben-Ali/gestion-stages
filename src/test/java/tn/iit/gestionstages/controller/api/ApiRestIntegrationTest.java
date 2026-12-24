package tn.iit.gestionstages.controller.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de bout en bout de l'API REST : filtre JWT, contrôleurs, services et base H2 en mémoire.
 * Les comptes viennent de DemoDataInitializer. MySQL n'est pas nécessaire.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "app.admin.email=admin@iit.tn",
        "app.admin.password=Admin@2026",
        "app.demo-data=true"
})
@AutoConfigureMockMvc
class ApiRestIntegrationTest {

    private static final String ADMIN = "admin@iit.tn";
    private static final String SAMI = "sami.trabelsi@iit.tn";
    private static final String LEILA = "leila.bensalah@iit.tn";
    private static final String AMINE = "amine.jlassi@iit.tn";

    @Autowired private MockMvc mvc;

    // ------------------------- Sécurité -------------------------

    @Test
    @DisplayName("Mauvais mot de passe → 401")
    void loginRefuse() throws Exception {
        mvc.perform(json(post("/api/auth/login"), "{\"email\":\"admin@iit.tn\",\"motDePasse\":\"faux\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou mot de passe incorrect"));
    }

    @Test
    @DisplayName("Sans token → 401 ; avec un token du mauvais rôle → 403")
    void controleDesRoles() throws Exception {
        mvc.perform(get("/api/admin/etudiants")).andExpect(status().isUnauthorized());
        mvc.perform(avec(AMINE, get("/api/admin/etudiants"))).andExpect(status().isForbidden());
        mvc.perform(avec(AMINE, get("/api/enseignant/stages"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Un enseignant ne peut pas ouvrir le stage d'un collègue → 403")
    void stageDUnCollegue() throws Exception {
        int stageDeSami = premierId(SAMI, "/api/enseignant/stages");
        mvc.perform(avec(LEILA, get("/api/enseignant/stages/" + stageDeSami)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Vous n'êtes pas l'encadrant de ce stage"));
    }

    // ------------------------- Administrateur -------------------------

    @Test
    @DisplayName("Le mot de passe n'apparaît jamais dans le JSON")
    void motDePasseJamaisExpose() throws Exception {
        mvc.perform(avec(ADMIN, get("/api/admin/etudiants").param("q", "jlassi")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].matricule").value("IIT2026001"))
                .andExpect(jsonPath("$[0].motDePasse").doesNotExist());
    }

    @Test
    @DisplayName("Entreprise : création 201, doublon 409, champs invalides 400, suppression 204, puis 404")
    void crudEntreprise() throws Exception {
        String corps = "{\"nom\":\"Test SARL\",\"emailContact\":\"\"}";
        String reponse = mvc.perform(json(avec(ADMIN, post("/api/admin/entreprises")), corps))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.emailContact").isEmpty())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(reponse, "$.id");

        mvc.perform(json(avec(ADMIN, post("/api/admin/entreprises")), corps)).andExpect(status().isConflict());
        mvc.perform(json(avec(ADMIN, post("/api/admin/entreprises")), "{\"nom\":\"\",\"emailContact\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.emailContact").value("L'email n'est pas valide"));

        mvc.perform(avec(ADMIN, delete("/api/admin/entreprises/" + id))).andExpect(status().isNoContent());
        mvc.perform(avec(ADMIN, get("/api/admin/entreprises/" + id))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Statistiques : tous les statuts sont présents")
    void statistiques() throws Exception {
        mvc.perform(avec(ADMIN, get("/api/admin/statistiques")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStages").isNumber())
                .andExpect(jsonPath("$.stagesParStatut.VALIDE").value(1));
    }

    // ------------------------- Scénario encadrant + étudiant -------------------------

    @Test
    @DisplayName("L'encadrant crée une étape, l'étudiant la déclare terminée, l'encadrant la voit à valider puis la rejette")
    void scenarioEtape() throws Exception {
        int stageId = premierId(AMINE, "/api/etudiant/stages");

        String etape = mvc.perform(json(avec(SAMI, post("/api/enseignant/stages/" + stageId + "/etapes")),
                        "{\"titre\":\"Soutenance\",\"ordre\":9,\"dateEcheance\":\"2027-05-30\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("A_FAIRE"))
                .andExpect(jsonPath("$.dateEcheance").value("2027-05-30"))
                .andReturn().getResponse().getContentAsString();
        int etapeId = JsonPath.read(etape, "$.id");

        mvc.perform(json(avec(AMINE, put("/api/etudiant/etapes/" + etapeId + "/avancement")),
                        "{\"avancement\":100,\"commentaire\":\"Prêt\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DECLAREE"));

        mvc.perform(avec(SAMI, get("/api/enseignant/etapes/a-valider")))
                .andExpect(jsonPath("$[*].id", hasItem(etapeId)));

        mvc.perform(json(avec(SAMI, post("/api/enseignant/etapes/" + etapeId + "/rejeter")), "{\"commentaire\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le motif du rejet est obligatoire"));
        mvc.perform(json(avec(SAMI, post("/api/enseignant/etapes/" + etapeId + "/rejeter")), "{\"commentaire\":\"À revoir\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REJETEE"));
    }

    @Test
    @DisplayName("Livrable : dépôt, refus d'un lien non http, suppression")
    void livrable() throws Exception {
        int stageId = premierId(AMINE, "/api/etudiant/stages");
        String url = "/api/etudiant/stages/" + stageId + "/livrables";

        mvc.perform(json(avec(AMINE, post(url)), "{\"titre\":\"X\",\"lien\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.lien").exists());

        String reponse = mvc.perform(json(avec(AMINE, post(url)), "{\"titre\":\"Rapport\",\"lien\":\"https://exemple.tn/r.pdf\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(reponse, "$.id");
        mvc.perform(avec(AMINE, delete("/api/etudiant/livrables/" + id))).andExpect(status().isNoContent());
    }

    // ------------------------- Outils -------------------------

    private MockHttpServletRequestBuilder avec(String email, MockHttpServletRequestBuilder requete) throws Exception {
        String motDePasse = email.equals(ADMIN) ? "Admin@2026"
                : email.equals(AMINE) ? "Etudiant@2026" : "Enseignant@2026";
        String reponse = mvc.perform(json(post("/api/auth/login"),
                        "{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(reponse, "$.accessToken");
        return requete.header("Authorization", "Bearer " + token);
    }

    private int premierId(String email, String url) throws Exception {
        String reponse = mvc.perform(avec(email, get(url)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$[0].id");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requete, String corps) {
        return requete.contentType(MediaType.APPLICATION_JSON).content(corps);
    }
}
