package com.estoc.model;

import java.util.Objects;

public class Article {

    private final String codi;      // identitat: no canvia mai
    private String nom;
    private int estoc;
    private final int estocMinim;

    public Article(String codi, String nom, int estoc, int estocMinim) {
        if (codi == null || codi.isBlank()) {
            throw new IllegalArgumentException("El codi és obligatori");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("El nom és obligatori");
        }
        if (estoc < 0) {
            throw new IllegalArgumentException("L'estoc no pot ser negatiu");
        }
        if (estocMinim < 0) {
            throw new IllegalArgumentException("L'estoc mínim no pot ser negatiu");
        }
        this.codi = codi.trim();
        this.nom = nom.trim();
        this.estoc = estoc;
        this.estocMinim = estocMinim;
    }

    public String getCodi() { return codi; }
    public String getNom() { return nom; }
    public int getEstoc() { return estoc; }
    public int getEstocMinim() { return estocMinim; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("El nom és obligatori");
        }
        this.nom = nom.trim();
    }

    public void afegirEstoc(int quantitat) {
        validarQuantitat(quantitat);
        estoc += quantitat;
    }

    public void treureEstoc(int quantitat) {
        validarQuantitat(quantitat);
        if (quantitat > estoc) {
            throw new EstocInsuficientException(codi, estoc, quantitat);
        }
        estoc -= quantitat;
    }

    public boolean estaSotaMinim() {
        return estoc < estocMinim;
    }

    private static void validarQuantitat(int quantitat) {
        if (quantitat <= 0) {
            throw new IllegalArgumentException("La quantitat ha de ser positiva");
        }
    }

    // Dos articles són "el mateix" si tenen el mateix codi.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Article altre)) return false;
        return codi.equals(altre.codi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codi);
    }

    @Override
    public String toString() {
        return "Article{codi=" + codi + ", nom=" + nom
                + ", estoc=" + estoc + ", estocMinim=" + estocMinim + "}";
    }
}