package com.universite.gestion.service;

import com.universite.gestion.dto.InscriptionDto;
import com.universite.gestion.dto.InscriptionRequest;
import com.universite.gestion.exception.ConflitException;
import com.universite.gestion.exception.RessourceIntrouvableException;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.FormationRepository;
import com.universite.gestion.repository.InscriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InscriptionService {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final FormationRepository formations;

    public InscriptionService(InscriptionRepository inscriptions,
                              EtudiantRepository etudiants,
                              FormationRepository formations) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.formations = formations;
    }

    /** Liste les inscriptions, filtrées par étudiant et/ou par formation. */
    @Transactional(readOnly = true)
    public List<InscriptionDto> rechercher(Long etudiantId, Long formationId) {
        List<Inscription> resultat;
        if (etudiantId != null && formationId != null) {
            resultat = inscriptions.findByEtudiantIdAndFormationId(etudiantId, formationId);
        } else if (etudiantId != null) {
            resultat = inscriptions.findByEtudiantId(etudiantId);
        } else if (formationId != null) {
            resultat = inscriptions.findByFormationId(formationId);
        } else {
            resultat = inscriptions.findAll();
        }
        return resultat.stream().map(InscriptionDto::depuis).toList();
    }

    @Transactional(readOnly = true)
    public InscriptionDto trouver(Long id) {
        return InscriptionDto.depuis(charger(id));
    }

    /**
     * Inscrit un étudiant à une formation.
     * Règles métier : l'étudiant et la formation existent (404),
     * pas de double inscription (409), la formation n'est pas complète (409).
     */
    public InscriptionDto inscrire(InscriptionRequest requete) {
        Etudiant etudiant = etudiants.findById(requete.etudiantId())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Étudiant " + requete.etudiantId() + " introuvable"));
        Formation formation = formations.findById(requete.formationId())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Formation " + requete.formationId() + " introuvable"));

        if (inscriptions.existsByEtudiantIdAndFormationId(etudiant.getId(), formation.getId())) {
            throw new ConflitException("L'étudiant est déjà inscrit à cette formation");
        }
        verifierPlacesDisponibles(formation);

        return InscriptionDto.depuis(inscriptions.save(new Inscription(etudiant, formation)));
    }

    /** Change le statut (ACTIVE / ANNULEE). Réactiver une inscription consomme une place. */
    public InscriptionDto changerStatut(Long id, StatutInscription nouveauStatut) {
        Inscription inscription = charger(id);
        if (nouveauStatut == StatutInscription.ACTIVE
                && inscription.getStatut() != StatutInscription.ACTIVE) {
            verifierPlacesDisponibles(inscription.getFormation());
        }
        inscription.setStatut(nouveauStatut);
        return InscriptionDto.depuis(inscriptions.save(inscription));
    }

    public void supprimer(Long id) {
        inscriptions.delete(charger(id));
    }

    private void verifierPlacesDisponibles(Formation formation) {
        long actives = inscriptions.countByFormationIdAndStatut(formation.getId(), StatutInscription.ACTIVE);
        if (actives >= formation.getCapacite()) {
            throw new ConflitException("La formation est complète");
        }
    }

    private Inscription charger(Long id) {
        return inscriptions.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Inscription " + id + " introuvable"));
    }
}
