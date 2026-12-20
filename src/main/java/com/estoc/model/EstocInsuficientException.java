package com.estoc.model;

/**
 * Es llança quan es vol treure més unitats de les que hi ha en estoc.
 * És unchecked (RuntimeException): no obliga cada crida a fer try/catch.
 */
public class EstocInsuficientException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EstocInsuficientException(String codi, int disponible, int demanat) {
        super("Estoc insuficient per a l'article " + codi
                + ": disponible " + disponible + ", demanat " + demanat);
    }
}