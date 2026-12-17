package com.universite.gestion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

/** Tests de la couche d'accès aux données sur une base H2 en mémoire. */
@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private FormationRepository formations;

    @Autowired
    private InscriptionRepository inscriptions;

    @Test
    void enregistrerUnEtudiantLuiAttribueUnIdentifiant() {
        Etudiant etudiant = etudiants.save(new Etudiant("Alaoui", "Sara", "sara@univ.ma"));
        assertThat(etudiant.getId()).isNotNull();
        assertThat(etudiants.count()).isEqualTo(1);
    }

    @Test
    void deuxEtudiantsNePeuventPasAvoirLeMemeEmail() {
        etudiants.saveAndFlush(new Etudiant("Alaoui", "Sara", "sara@univ.ma"));
        assertThrows(DataIntegrityViolationException.class,
                () -> etudiants.saveAndFlush(new Etudiant("Autre", "Nom", "sara@univ.ma")));
    }

    @Test
    void unEtudiantSupprimeNApparaitPlusDansFindAll() {
        Etudiant etudiant = etudiants.saveAndFlush(new Etudiant("Benali", "Karim", "karim@univ.ma"));
        etudiants.deleteById(etudiant.getId());
        etudiants.flush();
        assertThat(etudiants.findAll()).noneMatch(e -> e.getId().equals(etudiant.getId()));
    }

    @Test
    void rechercheParNomOuPrenomSansTenirCompteDesMajuscules() {
        etudiants.save(new Etudiant("Alaoui", "Sara", "sara@univ.ma"));
        etudiants.save(new Etudiant("Benali", "Karim", "karim@univ.ma"));

        assertThat(etudiants.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc("ALA", "ALA"))
                .extracting(Etudiant::getNom).containsExactly("Alaoui");
        assertThat(etudiants.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc("kar", "kar"))
                .extracting(Etudiant::getNom).containsExactly("Benali");
    }

    @Test
    void rechercheParFormationNeRetientQueLesInscriptionsActives() {
        Etudiant sara = etudiants.save(new Etudiant("Alaoui", "Sara", "sara@univ.ma"));
        Etudiant karim = etudiants.save(new Etudiant("Benali", "Karim", "karim@univ.ma"));
        Formation devops = formations.save(new Formation("DEVOPS", "DevOps", null, 10));
        inscriptions.save(new Inscription(sara, devops));
        Inscription annulee = new Inscription(karim, devops);
        annulee.setStatut(StatutInscription.ANNULEE);
        inscriptions.save(annulee);

        assertThat(etudiants.findByFormationCode("devops"))
                .extracting(Etudiant::getNom).containsExactly("Alaoui");
    }
}
