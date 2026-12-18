package tn.iit.gestionstages.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.*;
import tn.iit.gestionstages.enums.ModeReunion;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.enums.TypeObservation;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Données de démonstration (pour les coéquipiers, les tests manuels et la vidéo).
 * Elles passent par les SERVICES : toutes les règles métier sont donc appliquées.
 *
 * Activé par app.demo-data=true, et seulement si la base ne contient encore aucun étudiant.
 * Mots de passe : Enseignant@2026 pour les enseignants, Etudiant@2026 pour les étudiants.
 */
@Slf4j
@Component
@Order(2)
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private static final String MDP_ENSEIGNANT = "Enseignant@2026";
    private static final String MDP_ETUDIANT = "Etudiant@2026";

    private final EtudiantRepository etudiantRepository;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() > 0) {
            return;
        }
        LocalDate aujourdhui = LocalDate.now();

        // ---------------- Enseignants ----------------
        Enseignant sami = enseignantService.creer(enseignant("Trabelsi", "Sami", "sami.trabelsi@iit.tn",
                "Maître assistant", "Informatique"), MDP_ENSEIGNANT);
        Enseignant leila = enseignantService.creer(enseignant("Ben Salah", "Leila", "leila.bensalah@iit.tn",
                "Maître de conférences", "Réseaux et sécurité"), MDP_ENSEIGNANT);
        Enseignant karim = enseignantService.creer(enseignant("Gharbi", "Karim", "karim.gharbi@iit.tn",
                "Assistant", "Génie logiciel"), MDP_ENSEIGNANT);

        // ---------------- Étudiants ----------------
        Etudiant amine = etudiantService.creer(etudiant("Jlassi", "Amine", "amine.jlassi@iit.tn",
                "IIT2026001", "Génie informatique"), MDP_ETUDIANT);
        Etudiant yasmine = etudiantService.creer(etudiant("Feki", "Yasmine", "yasmine.feki@iit.tn",
                "IIT2026002", "Cybersécurité"), MDP_ETUDIANT);
        Etudiant omar = etudiantService.creer(etudiant("Chaabane", "Omar", "omar.chaabane@iit.tn",
                "IIT2026003", "Génie logiciel"), MDP_ETUDIANT);
        Etudiant nour = etudiantService.creer(etudiant("Bouaziz", "Nour", "nour.bouaziz@iit.tn",
                "IIT2026004", "Réseaux et télécoms"), MDP_ETUDIANT);
        Etudiant mehdi = etudiantService.creer(etudiant("Kallel", "Mehdi", "mehdi.kallel@iit.tn",
                "IIT2026005", "Data science"), MDP_ETUDIANT);
        etudiantService.creer(etudiant("Masmoudi", "Ines", "ines.masmoudi@iit.tn",
                "IIT2026006", "Génie informatique"), MDP_ETUDIANT); // sans stage

        // ---------------- Entreprises (fictives) ----------------
        Entreprise sfaxSoft = entrepriseService.creer(entreprise("SfaxSoft Solutions", "Développement logiciel",
                "Route de Tunis km 4, Sfax", "rh@sfaxsoft.example", "Mme Rania Ayadi"));
        Entreprise cyberShield = entrepriseService.creer(entreprise("CyberShield Tunisie", "Cybersécurité",
                "Les Berges du Lac, Tunis", "stages@cybershield.example", "M. Walid Hamdi"));
        Entreprise dataMed = entrepriseService.creer(entreprise("DataMed Analytics", "Data et santé",
                "Technopole de Sousse", "contact@datamed.example", "Mme Sonia Mejri"));
        Entreprise netCom = entrepriseService.creer(entreprise("NetCom Services", "Télécommunications",
                "Zone industrielle, Monastir", "rh@netcom.example", "M. Anis Zouari"));

        // ---------------- Stage 1 : EN_COURS, étapes à différents états ----------------
        Stage s1 = stageService.creer(stage("Plateforme de gestion des réservations",
                "Application web Spring Boot + React pour gérer les réservations de salles.",
                aujourdhui.minusWeeks(6), aujourdhui.plusWeeks(10)), amine.getId(), sfaxSoft.getId());
        stageService.affecterEncadrant(s1.getId(), sami.getId());

        EtapeStage s1e1 = etapeService.ajouter(s1.getId(), etape(1, "Analyse des besoins", aujourdhui.minusWeeks(3)), sami.getId());
        EtapeStage s1e2 = etapeService.ajouter(s1.getId(), etape(2, "Conception UML", aujourdhui.plusDays(3)), sami.getId());
        EtapeStage s1e3 = etapeService.ajouter(s1.getId(), etape(3, "Développement", aujourdhui.plusWeeks(6)), sami.getId());
        etapeService.ajouter(s1.getId(), etape(4, "Tests et déploiement", aujourdhui.plusWeeks(9)), sami.getId());

        etapeService.declarerAvancement(s1e1.getId(), amine.getId(), 100, "Cahier des charges rédigé et validé par l'entreprise.");
        etapeService.valider(s1e1.getId(), sami.getId(), "Analyse complète, bon travail.");
        etapeService.declarerAvancement(s1e2.getId(), amine.getId(), 100, "Diagrammes de classes et de séquence terminés.");
        etapeService.declarerAvancement(s1e3.getId(), amine.getId(), 40, "Module d'authentification et CRUD des salles faits.");

        ReunionSuivi r1 = reunionService.planifier(s1.getId(),
                reunion(LocalDateTime.now().minusWeeks(2), ModeReunion.PRESENTIEL, "Salle B12", "Validation de l'analyse"),
                sami.getId());
        reunionService.ajouterCompteRendu(r1.getId(),
                "Analyse validée. Prochaine étape : diagrammes UML avant la fin du mois.", sami.getId());
        observationService.ajouter(s1.getId(), observation("Prévoir des tests unitaires dès le début du développement.",
                TypeObservation.RECOMMANDATION), sami.getId(), r1.getId());
        reunionService.planifier(s1.getId(),
                reunion(LocalDateTime.now().plusWeeks(1), ModeReunion.EN_LIGNE, "https://meet.example/stage-amine", "Revue de la conception"),
                sami.getId());

        livrableService.deposer(s1.getId(), livrable("Cahier des charges",
                "https://drive.example/amine/cahier-des-charges.pdf"), amine.getId(), s1e1.getId());
        livrableService.deposer(s1.getId(), livrable("Dépôt GitHub du projet",
                "https://github.com/example/reservations"), amine.getId(), null);

        // ---------------- Stage 2 : EN_COURS ----------------
        Stage s2 = stageService.creer(stage("Mise en place d'un SOC open source",
                "Déploiement de Wazuh et rédaction de règles de détection.",
                aujourdhui.minusWeeks(4), aujourdhui.plusWeeks(12)), yasmine.getId(), cyberShield.getId());
        stageService.affecterEncadrant(s2.getId(), leila.getId());

        EtapeStage s2e1 = etapeService.ajouter(s2.getId(), etape(1, "État de l'art des SIEM", aujourdhui.minusWeeks(1)), leila.getId());
        EtapeStage s2e2 = etapeService.ajouter(s2.getId(), etape(2, "Déploiement de Wazuh", aujourdhui.plusWeeks(4)), leila.getId());
        etapeService.ajouter(s2.getId(), etape(3, "Règles de détection", aujourdhui.plusWeeks(10)), leila.getId());

        etapeService.declarerAvancement(s2e1.getId(), yasmine.getId(), 100, "Comparatif Wazuh / ELK / Splunk terminé.");
        etapeService.valider(s2e1.getId(), leila.getId(), null);
        etapeService.declarerAvancement(s2e2.getId(), yasmine.getId(), 60, "Manager et 3 agents installés.");
        observationService.ajouter(s2.getId(), observation("Documenter chaque étape d'installation dans le rapport.",
                TypeObservation.OBSERVATION), leila.getId(), null);

        // ---------------- Stage 3 : VALIDE (stage passé) ----------------
        Stage s3 = stageService.creer(stage("Application mobile de suivi des patients",
                "Application Flutter connectée à une API REST.",
                aujourdhui.minusMonths(10), aujourdhui.minusMonths(6)), omar.getId(), dataMed.getId());
        stageService.affecterEncadrant(s3.getId(), karim.getId());
        EtapeStage s3e1 = etapeService.ajouter(s3.getId(), etape(1, "Conception", aujourdhui.minusMonths(8)), karim.getId());
        EtapeStage s3e2 = etapeService.ajouter(s3.getId(), etape(2, "Réalisation", aujourdhui.minusMonths(6)), karim.getId());
        etapeService.declarerAvancement(s3e1.getId(), omar.getId(), 100, null);
        etapeService.valider(s3e1.getId(), karim.getId(), null);
        etapeService.declarerAvancement(s3e2.getId(), omar.getId(), 100, null);
        etapeService.valider(s3e2.getId(), karim.getId(), "Très bon stage.");
        stageService.changerStatut(s3.getId(), StatutStage.TERMINE);
        stageService.changerStatut(s3.getId(), StatutStage.VALIDE);

        // ---------------- Stage 4 : AFFECTE (en attente d'encadrant) ----------------
        stageService.creer(stage("Supervision réseau avec Zabbix",
                "Mise en place de la supervision du réseau de l'entreprise.",
                aujourdhui.plusWeeks(1), aujourdhui.plusWeeks(17)), nour.getId(), netCom.getId());

        // ---------------- Stage 5 : EN_COURS, étape rejetée ----------------
        Stage s5 = stageService.creer(stage("Tableau de bord décisionnel",
                "Tableaux de bord Power BI à partir des données de l'entreprise.",
                aujourdhui.minusWeeks(5), aujourdhui.plusWeeks(11)), mehdi.getId(), dataMed.getId());
        stageService.affecterEncadrant(s5.getId(), sami.getId());
        EtapeStage s5e1 = etapeService.ajouter(s5.getId(), etape(1, "Collecte et nettoyage des données", aujourdhui.minusDays(2)), sami.getId());
        etapeService.ajouter(s5.getId(), etape(2, "Modélisation de l'entrepôt", aujourdhui.plusWeeks(5)), sami.getId());
        etapeService.declarerAvancement(s5e1.getId(), mehdi.getId(), 100, "Données nettoyées.");
        etapeService.rejeter(s5e1.getId(), sami.getId(), "Il manque la documentation des règles de nettoyage.");

        log.info("Données de démonstration créées : 3 enseignants, 6 étudiants, 4 entreprises, 5 stages.");
    }

    // ---------------- Fabriques ----------------

    private static Enseignant enseignant(String nom, String prenom, String email, String grade, String departement) {
        Enseignant e = new Enseignant();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setGrade(grade);
        e.setDepartement(departement);
        return e;
    }

    private static Etudiant etudiant(String nom, String prenom, String email, String matricule, String filiere) {
        Etudiant e = new Etudiant();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setMatricule(matricule);
        e.setFiliere(filiere);
        e.setNiveau("4ème année");
        return e;
    }

    private static Entreprise entreprise(String nom, String secteur, String adresse, String email, String tuteur) {
        Entreprise e = new Entreprise();
        e.setNom(nom);
        e.setSecteur(secteur);
        e.setAdresse(adresse);
        e.setEmailContact(email);
        e.setTuteurEntreprise(tuteur);
        return e;
    }

    private static Stage stage(String sujet, String description, LocalDate debut, LocalDate fin) {
        Stage s = new Stage();
        s.setSujet(sujet);
        s.setDescription(description);
        s.setDateDebut(debut);
        s.setDateFin(fin);
        return s;
    }

    private static EtapeStage etape(int ordre, String titre, LocalDate echeance) {
        EtapeStage e = new EtapeStage();
        e.setOrdre(ordre);
        e.setTitre(titre);
        e.setDateEcheance(echeance);
        return e;
    }

    private static ReunionSuivi reunion(LocalDateTime date, ModeReunion mode, String lieu, String ordreDuJour) {
        ReunionSuivi r = new ReunionSuivi();
        r.setDateReunion(date);
        r.setMode(mode);
        r.setLieu(lieu);
        r.setOrdreDuJour(ordreDuJour);
        return r;
    }

    private static Observation observation(String contenu, TypeObservation type) {
        Observation o = new Observation();
        o.setContenu(contenu);
        o.setType(type);
        return o;
    }

    private static Livrable livrable(String titre, String lien) {
        Livrable l = new Livrable();
        l.setTitre(titre);
        l.setLien(lien);
        return l;
    }
}
