package com.universite.gestion.config;

import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.Inscription;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.FormationRepository;
import com.universite.gestion.repository.InscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Insère quelques données de démonstration au premier démarrage (base vide).
 * Désactivable avec UNIFLOW_DEMO=false (désactivé dans les tests).
 */
@Component
@ConditionalOnProperty(name = "uniflow.donnees-demo", havingValue = "true", matchIfMissing = true)
public class DonneesDemo implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesDemo.class);

    private final EtudiantRepository etudiants;
    private final FormationRepository formations;
    private final InscriptionRepository inscriptions;

    public DonneesDemo(EtudiantRepository etudiants, FormationRepository formations,
                       InscriptionRepository inscriptions) {
        this.etudiants = etudiants;
        this.formations = formations;
        this.inscriptions = inscriptions;
    }

    @Override
    public void run(String... args) {
        if (etudiants.count() > 0 || formations.count() > 0) {
            return;
        }
        Formation devops = formations.save(new Formation("DEVOPS", "DevOps et industrialisation logicielle",
                "Git, Docker, Kubernetes, CI/CD", 30));
        Formation java = formations.save(new Formation("JAVA", "Programmation Java avancée",
                "Spring Boot, JPA, tests", 25));
        formations.save(new Formation("CLOUD", "Cloud Computing", "IaaS, PaaS, SaaS", 2));

        Etudiant sara = etudiants.save(new Etudiant("Alaoui", "Sara", "sara.alaoui@univ.ma"));
        Etudiant karim = etudiants.save(new Etudiant("Benali", "Karim", "karim.benali@univ.ma"));
        etudiants.save(new Etudiant("Idrissi", "Yasmine", "yasmine.idrissi@univ.ma"));

        inscriptions.save(new Inscription(sara, devops));
        inscriptions.save(new Inscription(karim, devops));
        inscriptions.save(new Inscription(sara, java));
        LOG.info("Données de démonstration UniFlow insérées");
    }
}
