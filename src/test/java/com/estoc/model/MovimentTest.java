package com.estoc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MovimentTest {

    @Test
    void unMovimentNouNoTeIdPeroSiData() {
        Moviment m = Moviment.nou("A-001", TipusMoviment.SORTIDA, 3);

        assertNull(m.id());
        assertNotNull(m.data());
        assertEquals(TipusMoviment.SORTIDA, m.tipus());
        assertEquals(3, m.quantitat());
    }

    @Test
    void quantitatZeroLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> Moviment.nou("A-001", TipusMoviment.ENTRADA, 0));
    }

    @Test
    void tipusNullLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> Moviment.nou("A-001", null, 5));
    }

    @Test
    void codiArticleBuitLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> Moviment.nou(" ", TipusMoviment.ENTRADA, 5));
    }

    @Test
    void dosMovimentsAmbLesMateixesDadesSonIguals() {
        LocalDateTime ara = LocalDateTime.of(2026, 12, 19, 10, 30);
        Moviment a = new Moviment(1L, "A-001", TipusMoviment.ENTRADA, 5, ara);
        Moviment b = new Moviment(1L, "A-001", TipusMoviment.ENTRADA, 5, ara);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}