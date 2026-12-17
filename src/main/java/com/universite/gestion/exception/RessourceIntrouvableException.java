package com.universite.gestion.exception;

/** Levée quand l'élément demandé n'existe pas : renvoyée en HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
