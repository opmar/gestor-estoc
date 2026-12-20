package com.estoc.model;

/** Es llança quan es treballa amb un codi d'article que no existeix a la base de dades. */
public class ArticleNoTrobatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ArticleNoTrobatException(String codi) {
        super("No existeix cap article amb codi " + codi);
    }
}
