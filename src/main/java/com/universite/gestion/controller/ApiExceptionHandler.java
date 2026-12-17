package com.universite.gestion.controller;

import com.universite.gestion.dto.ErreurApi;
import com.universite.gestion.exception.ConflitException;
import com.universite.gestion.exception.RessourceIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduit les exceptions en réponses HTTP claires, toutes au même format JSON (ErreurApi).
 * 400 = données invalides, 404 = introuvable, 409 = conflit avec une règle métier.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // 400 : une règle de validation n'est pas respectée (@NotBlank, @Email, @Min...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> donneesInvalides(MethodArgumentNotValidException ex, HttpServletRequest requete) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erreur -> erreur.getDefaultMessage())
                .orElse("Données invalides");
        return reponse(HttpStatus.BAD_REQUEST, message, requete);
    }

    // 400 : JSON mal formé ou valeur impossible (ex. statut inconnu)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> jsonIllisible(HttpMessageNotReadableException ex, HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST, "Le corps de la requête est illisible ou mal formé", requete);
    }

    // 400 : paramètre de mauvais type (ex. /api/etudiants/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurApi> mauvaisType(MethodArgumentTypeMismatchException ex, HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST, "Le paramètre '" + ex.getName() + "' n'a pas le bon format", requete);
    }

    // 404 : étudiant, formation ou inscription introuvable
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurApi> introuvable(RessourceIntrouvableException ex, HttpServletRequest requete) {
        return reponse(HttpStatus.NOT_FOUND, ex.getMessage(), requete);
    }

    // 409 : règle métier violée (doublon, formation complète...)
    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurApi> conflit(ConflitException ex, HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage(), requete);
    }

    // 409 : filet de sécurité si la base refuse une écriture (contrainte d'unicité)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> contrainteBase(DataIntegrityViolationException ex, HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT, "Cette donnée existe déjà ou viole une contrainte", requete);
    }

    private ResponseEntity<ErreurApi> reponse(HttpStatus status, String message, HttpServletRequest requete) {
        ErreurApi erreur = new ErreurApi(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, requete.getRequestURI());
        return ResponseEntity.status(status).body(erreur);
    }
}
