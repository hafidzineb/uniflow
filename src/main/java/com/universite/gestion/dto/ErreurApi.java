package com.universite.gestion.dto;

import java.time.LocalDateTime;

/** Format unique de toutes les réponses d'erreur de l'API. */
public record ErreurApi(
        LocalDateTime horodatage,
        int status,
        String erreur,
        String message,
        String chemin) {
}
