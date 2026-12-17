package com.universite.gestion.exception;

/** Levée quand une règle métier est violée (doublon, formation complète...) : renvoyée en HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
