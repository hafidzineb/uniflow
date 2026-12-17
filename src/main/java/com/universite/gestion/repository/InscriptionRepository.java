package com.universite.gestion.repository;

import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndFormationId(Long etudiantId, Long formationId);

    boolean existsByFormationId(Long formationId);

    long countByFormationIdAndStatut(Long formationId, StatutInscription statut);

    List<Inscription> findByEtudiantId(Long etudiantId);

    List<Inscription> findByFormationId(Long formationId);

    List<Inscription> findByEtudiantIdAndFormationId(Long etudiantId, Long formationId);

    void deleteByEtudiantId(Long etudiantId);
}
