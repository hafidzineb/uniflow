package com.universite.gestion.dto;

import com.universite.gestion.model.StatutInscription;
import jakarta.validation.constraints.NotNull;

/** Corps de la requête PUT /api/inscriptions/{id} : changement de statut. */
public record StatutRequest(
        @NotNull(message = "Le statut est obligatoire") StatutInscription statut) {
}
