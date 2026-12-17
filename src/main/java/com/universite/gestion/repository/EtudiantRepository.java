package com.universite.gestion.repository;

import com.universite.gestion.model.Etudiant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByEmail(String email);

    boolean existsByEmail(String email);

    // Recherche par nom ou prénom (partiel, sans tenir compte des majuscules)
    List<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc(String nom, String prenom);

    // Étudiants inscrits (inscription active) à une formation, désignée par son code
    @Query("""
            select distinct i.etudiant from Inscription i
            where upper(i.formation.code) = upper(:code)
              and i.statut = com.universite.gestion.model.StatutInscription.ACTIVE
            order by i.etudiant.nom
            """)
    List<Etudiant> findByFormationCode(@Param("code") String code);

    // Combinaison des deux critères : nom et formation
    @Query("""
            select distinct i.etudiant from Inscription i
            where upper(i.formation.code) = upper(:code)
              and i.statut = com.universite.gestion.model.StatutInscription.ACTIVE
              and (lower(i.etudiant.nom) like lower(concat('%', :nom, '%'))
                   or lower(i.etudiant.prenom) like lower(concat('%', :nom, '%')))
            order by i.etudiant.nom
            """)
    List<Etudiant> findByNomAndFormationCode(@Param("nom") String nom, @Param("code") String code);
}
