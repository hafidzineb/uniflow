package com.universite.gestion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.universite.gestion.dto.InscriptionDto;
import com.universite.gestion.dto.InscriptionRequest;
import com.universite.gestion.exception.ConflitException;
import com.universite.gestion.exception.RessourceIntrouvableException;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.StatutInscription;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.FormationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Tests des règles métier des inscriptions. */
@DataJpaTest
@ActiveProfiles("test")
@Import(InscriptionService.class)
class InscriptionServiceTest {

    @Autowired
    private InscriptionService service;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private FormationRepository formations;

    private Etudiant sara;
    private Etudiant karim;
    private Formation cloud;

    @BeforeEach
    void preparer() {
        sara = etudiants.save(new Etudiant("Alaoui", "Sara", "sara@univ.ma"));
        karim = etudiants.save(new Etudiant("Benali", "Karim", "karim@univ.ma"));
        cloud = formations.save(new Formation("CLOUD", "Cloud Computing", null, 1));
    }

    @Test
    void inscrireUnEtudiantCreeUneInscriptionActive() {
        InscriptionDto dto = service.inscrire(new InscriptionRequest(sara.getId(), cloud.getId()));
        assertThat(dto.statut()).isEqualTo(StatutInscription.ACTIVE);
        assertThat(dto.formationCode()).isEqualTo("CLOUD");
        assertThat(dto.dateInscription()).isNotNull();
    }

    @Test
    void unEtudiantNePeutPasSInscrireDeuxFoisALaMemeFormation() {
        Formation grande = formations.save(new Formation("JAVA", "Java", null, 10));
        service.inscrire(new InscriptionRequest(sara.getId(), grande.getId()));
        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest(sara.getId(), grande.getId())))
                .isInstanceOf(ConflitException.class)
                .hasMessage("L'étudiant est déjà inscrit à cette formation");
    }

    @Test
    void uneFormationCompleteRefuseLesNouvellesInscriptions() {
        service.inscrire(new InscriptionRequest(sara.getId(), cloud.getId()));
        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest(karim.getId(), cloud.getId())))
                .isInstanceOf(ConflitException.class)
                .hasMessage("La formation est complète");
    }

    @Test
    void annulerUneInscriptionLibereUnePlace() {
        InscriptionDto inscription = service.inscrire(new InscriptionRequest(sara.getId(), cloud.getId()));
        service.changerStatut(inscription.id(), StatutInscription.ANNULEE);

        InscriptionDto autre = service.inscrire(new InscriptionRequest(karim.getId(), cloud.getId()));
        assertThat(autre.statut()).isEqualTo(StatutInscription.ACTIVE);
    }

    @Test
    void inscrireUnEtudiantInconnuRenvoieIntrouvable() {
        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest(999L, cloud.getId())))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("Étudiant 999");
    }
}
