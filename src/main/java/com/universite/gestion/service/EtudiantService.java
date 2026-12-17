package com.universite.gestion.service;

import com.universite.gestion.exception.ConflitException;
import com.universite.gestion.exception.RessourceIntrouvableException;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.InscriptionRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiants;
    private final InscriptionRepository inscriptions;

    public EtudiantService(EtudiantRepository etudiants, InscriptionRepository inscriptions) {
        this.etudiants = etudiants;
        this.inscriptions = inscriptions;
    }

    /** Liste les étudiants, éventuellement filtrés par nom et/ou par code de formation. */
    @Transactional(readOnly = true)
    public List<Etudiant> rechercher(String nom, String codeFormation) {
        boolean parNom = StringUtils.hasText(nom);
        boolean parFormation = StringUtils.hasText(codeFormation);
        if (parNom && parFormation) {
            return etudiants.findByNomAndFormationCode(nom.trim(), codeFormation.trim());
        }
        if (parNom) {
            return etudiants.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc(nom.trim(), nom.trim());
        }
        if (parFormation) {
            return etudiants.findByFormationCode(codeFormation.trim());
        }
        return etudiants.findAll(Sort.by("nom"));
    }

    @Transactional(readOnly = true)
    public Etudiant trouver(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant " + id + " introuvable"));
    }

    public Etudiant creer(Etudiant etudiant) {
        if (etudiants.existsByEmail(etudiant.getEmail())) {
            throw new ConflitException("Cet email est déjà utilisé");
        }
        return etudiants.save(etudiant);
    }

    public Etudiant modifier(Long id, Etudiant donnees) {
        Etudiant etudiant = trouver(id);
        etudiants.findByEmail(donnees.getEmail())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new ConflitException("Cet email est déjà utilisé");
                });
        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        return etudiants.save(etudiant);
    }

    /** Supprime l'étudiant et ses inscriptions. */
    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        inscriptions.deleteByEtudiantId(etudiant.getId());
        etudiants.delete(etudiant);
    }
}
