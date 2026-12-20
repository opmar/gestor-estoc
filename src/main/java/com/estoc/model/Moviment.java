package com.estoc.model;

import java.time.LocalDateTime;

/**
 * Registre immutable d'una entrada o sortida d'estoc.
 * L'id és null fins que la base de dades l'assigna.
 */
public record Moviment(Long id, String codiArticle, TipusMoviment tipus,
                       int quantitat, LocalDateTime data) {

    // Constructor compacte: validacions que s'executen sempre
    public Moviment {
        if (codiArticle == null || codiArticle.isBlank()) {
            throw new IllegalArgumentException("El codi de l'article és obligatori");
        }
        if (tipus == null) {
            throw new IllegalArgumentException("El tipus és obligatori");
        }
        if (quantitat <= 0) {
            throw new IllegalArgumentException("La quantitat ha de ser positiva");
        }
        if (data == null) {
            throw new IllegalArgumentException("La data és obligatòria");
        }
    }

    // Fàbrica per a un moviment nou, encara sense id
    public static Moviment nou(String codiArticle, TipusMoviment tipus, int quantitat) {
        return new Moviment(null, codiArticle, tipus, quantitat, LocalDateTime.now());
    }
}