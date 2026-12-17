package com.universite.gestion.dto;

import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;
import java.time.LocalDate;

/**
 * Représentation d'une inscription renvoyée par l'API.
 * On n'expose pas l'entité directement : on évite les boucles JSON
 * et les problèmes de chargement paresseux (LAZY).
 */
public record InscriptionDto(
        Long id,
        Long etudiantId,
        String etudiantNom,
        Long formationId,
        String formationCode,
        String formationIntitule,
        LocalDate dateInscription,
        StatutInscription statut) {

    public static InscriptionDto depuis(Inscription inscription) {
        return new InscriptionDto(
                inscription.getId(),
                inscription.getEtudiant().getId(),
                inscription.getEtudiant().getNom(),
                inscription.getFormation().getId(),
                inscription.getFormation().getCode(),
                inscription.getFormation().getIntitule(),
                inscription.getDateInscription(),
                inscription.getStatut());
    }
}
