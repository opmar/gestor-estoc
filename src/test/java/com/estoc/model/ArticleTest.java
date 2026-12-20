package com.estoc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArticleTest {

    private Article articleDeProva() {
        return new Article("A-001", "Tauler 18mm", 10, 2);
    }

    // ---- Creació ----

    @Test
    void crearAmbCodiBuitLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Article(" ", "Tauler", 5, 1));
    }

    @Test
    void crearAmbCodiNullLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Article(null, "Tauler", 5, 1));
    }

    @Test
    void crearAmbNomBuitLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Article("A-001", "", 5, 1));
    }

    @Test
    void crearAmbEstocNegatiuLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Article("A-001", "Tauler", -1, 1));
    }

    // ---- Moviments d'estoc ----

    @Test
    void afegirEstocSumaLaQuantitat() {
        Article a = articleDeProva();
        a.afegirEstoc(5);
        assertEquals(15, a.getEstoc());
    }

    @Test
    void treureEstocRestaLaQuantitat() {
        Article a = articleDeProva();
        a.treureEstoc(3);
        assertEquals(7, a.getEstoc());
    }

    @Test
    void treureTotElsEstocEsPermes() {
        Article a = articleDeProva();
        a.treureEstoc(10);
        assertEquals(0, a.getEstoc());
    }

    @Test
    void treureMesDelDisponibleLlancaExcepcioIEstocNoCanvia() {
        Article a = articleDeProva();

        EstocInsuficientException e = assertThrows(EstocInsuficientException.class,
                () -> a.treureEstoc(11));

        assertEquals(10, a.getEstoc());
        assertTrue(e.getMessage().contains("A-001"));
    }

    @Test
    void quantitatZeroONegativaLlancaExcepcio() {
        Article a = articleDeProva();
        assertThrows(IllegalArgumentException.class, () -> a.afegirEstoc(0));
        assertThrows(IllegalArgumentException.class, () -> a.treureEstoc(-2));
        assertEquals(10, a.getEstoc());
    }

    // ---- Estoc mínim ----

    @Test
    void estaSotaMinimQuanLEstocEsInferior() {
        Article a = new Article("A-001", "Tauler", 2, 3);
        assertTrue(a.estaSotaMinim());
    }

    @Test
    void noEstaSotaMinimQuanLEstocEsIgualAlMinim() {
        Article a = new Article("A-001", "Tauler", 3, 3);
        assertFalse(a.estaSotaMinim());
    }

    @Test
    void passaASotaMinimDespresDeTreureEstoc() {
        Article a = new Article("A-001", "Tauler", 3, 3);
        a.treureEstoc(1);
        assertTrue(a.estaSotaMinim());
    }

    // ---- Igualtat ----

    @Test
    void articlesAmbElMateixCodiSonIgualsEncaraQueCanviiElNom() {
        Article a = new Article("A-001", "Tauler 18mm", 10, 2);
        Article b = new Article("A-001", "Un altre nom", 0, 0);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void articlesAmbDiferentCodiNoSonIguals() {
        Article a = new Article("A-001", "Tauler", 10, 2);
        Article b = new Article("A-002", "Tauler", 10, 2);

        assertNotEquals(a, b);
    }
}