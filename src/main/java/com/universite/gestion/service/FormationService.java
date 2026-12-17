package com.universite.gestion.service;

import com.universite.gestion.exception.ConflitException;
import com.universite.gestion.exception.RessourceIntrouvableException;
import com.universite.gestion.model.Formation;
import com.universite.gestion.repository.FormationRepository;
import com.universite.gestion.repository.InscriptionRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class FormationService {

    private final FormationRepository formations;
    private final InscriptionRepository inscriptions;

    public FormationService(FormationRepository formations, InscriptionRepository inscriptions) {
        this.formations = formations;
        this.inscriptions = inscriptions;
    }

    /** Liste les formations, éventuellement filtrées par intitulé. */
    @Transactional(readOnly = true)
    public List<Formation> rechercher(String intitule) {
        if (StringUtils.hasText(intitule)) {
            return formations.findByIntituleContainingIgnoreCaseOrderByIntituleAsc(intitule.trim());
        }
        return formations.findAll(Sort.by("intitule"));
    }

    @Transactional(readOnly = true)
    public Formation trouver(Long id) {
        return formations.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Formation " + id + " introuvable"));
    }

    public Formation creer(Formation formation) {
        if (formations.existsByCodeIgnoreCase(formation.getCode())) {
            throw new ConflitException("Ce code de formation est déjà utilisé");
        }
        return formations.save(formation);
    }

    public Formation modifier(Long id, Formation donnees) {
        Formation formation = trouver(id);
        formations.findByCodeIgnoreCase(donnees.getCode())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new ConflitException("Ce code de formation est déjà utilisé");
                });
        formation.setCode(donnees.getCode());
        formation.setIntitule(donnees.getIntitule());
        formation.setDescription(donnees.getDescription());
        formation.setCapacite(donnees.getCapacite());
        return formations.save(formation);
    }

    /** Une formation qui a des inscriptions ne peut pas être supprimée (on protège l'historique). */
    public void supprimer(Long id) {
        Formation formation = trouver(id);
        if (inscriptions.existsByFormationId(formation.getId())) {
            throw new ConflitException("Impossible de supprimer une formation qui a des inscriptions");
        }
        formations.delete(formation);
    }
}
