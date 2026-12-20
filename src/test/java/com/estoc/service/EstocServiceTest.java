package com.estoc.service;

import com.estoc.db.Database;
import com.estoc.model.Article;
import com.estoc.model.ArticleNoTrobatException;
import com.estoc.model.EstocInsuficientException;
import com.estoc.model.Moviment;
import com.estoc.model.TipusMoviment;
import com.estoc.model.TotalSortides;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'integració: fan servir una H2 real, però en memòria i nova per a cada test,
 * així no depenen de l'ordre ni deixen fitxers.
 */
class EstocServiceTest {

    private EstocService servei;

    @BeforeEach
    void preparar() {
        Database database = Database.enMemoria();
        database.inicialitzarEsquema();
        servei = new EstocService(database);

        servei.donarDAlta(new Article("TAU-18", "Tauler 18 mm", 40, 10));
        servei.donarDAlta(new Article("PEU-01", "Peu metàl·lic", 15, 20));  // ja sota mínim
        servei.donarDAlta(new Article("FIX-05", "Cargol 5 mm", 100, 30));
    }

    private Article article(String codi) {
        return servei.llistarArticles().stream()
                .filter(a -> a.getCodi().equals(codi))
                .findFirst()
                .orElseThrow();
    }

    // ---- Alta ----

    @Test
    void elsArticlesDonatsDAltaEsPodenRecuperarOrdenatsPerCodi() {
        List<Article> articles = servei.llistarArticles();

        assertEquals(3, articles.size());
        assertEquals("FIX-05", articles.get(0).getCodi());
        assertEquals("TAU-18", articles.get(2).getCodi());
    }

    @Test
    void donarDAltaUnCodiRepetitLlancaExcepcio() {
        assertThrows(IllegalArgumentException.class,
                () -> servei.donarDAlta(new Article("TAU-18", "Un altre", 1, 1)));
    }

    // ---- Moviments ----

    @Test
    void unaEntradaAugmentaLEstocIGuardaElMoviment() {
        servei.registrarEntrada("TAU-18", 5);

        assertEquals(45, article("TAU-18").getEstoc());

        List<Moviment> historial = servei.historial("TAU-18");
        assertEquals(1, historial.size());
        assertEquals(TipusMoviment.ENTRADA, historial.get(0).tipus());
        assertEquals(5, historial.get(0).quantitat());
        assertNotNull(historial.get(0).id());       // l'id l'ha assignat la base de dades
    }

    @Test
    void unaSortidaDisminuiXLEstocIGuardaElMoviment() {
        servei.registrarSortida("TAU-18", 15);

        assertEquals(25, article("TAU-18").getEstoc());
        assertEquals(TipusMoviment.SORTIDA, servei.historial("TAU-18").get(0).tipus());
    }

    @Test
    void unaSortidaMesGranQueLEstocFallaISNoCanviaRes() {
        assertThrows(EstocInsuficientException.class,
                () -> servei.registrarSortida("PEU-01", 16));

        assertEquals(15, article("PEU-01").getEstoc());
        assertTrue(servei.historial("PEU-01").isEmpty());
    }

    @Test
    void unMovimentSobreUnArticleInexistentLlancaExcepcio() {
        assertThrows(ArticleNoTrobatException.class,
                () -> servei.registrarEntrada("NO-EXISTEIX", 1));
    }

    // ---- Informes SQL ----

    @Test
    void elTotalDeSortidesSumaPerArticleIInclouElsQueNoTenenSortides() {
        servei.registrarSortida("FIX-05", 80);
        servei.registrarSortida("FIX-05", 5);
        servei.registrarSortida("TAU-18", 25);
        servei.registrarEntrada("PEU-01", 10);      // una entrada no compta com a sortida

        List<TotalSortides> totals = servei.totalSortidesPerArticle();

        assertEquals(3, totals.size());             // LEFT JOIN: hi surten els tres articles
        assertEquals(new TotalSortides("FIX-05", "Cargol 5 mm", 85), totals.get(0));
        assertEquals("TAU-18", totals.get(1).codi());
        assertEquals(25, totals.get(1).totalSortides());
        assertEquals(0, totals.get(2).totalSortides());   // PEU-01: cap sortida
    }

    @Test
    void havingNomesDeixaElsArticlesAmbProuSortides() {
        servei.registrarSortida("FIX-05", 85);
        servei.registrarSortida("TAU-18", 25);

        List<TotalSortides> resultat = servei.articlesAmbSortidesAlMenys(30);

        assertEquals(1, resultat.size());
        assertEquals("FIX-05", resultat.get(0).codi());
    }

    // ---- Alertes: SQL contra streams ----

    @Test
    void lesAlertesPerSqlICallesPerStreamsDonenElsMateixosArticles() {
        servei.registrarSortida("FIX-05", 80);      // FIX-05: 20 < 30 -> sota mínim

        List<Article> perSql = servei.articlesSotaMinim();
        List<Article> perStreams = servei.articlesSotaMinimOrdenatsPerFalta();

        assertEquals(2, perSql.size());             // FIX-05 i PEU-01
        assertEquals(2, perStreams.size());
        assertTrue(perSql.containsAll(perStreams)); // fa servir equals per codi
    }

    @Test
    void elsStreamsOrdenenPerFaltaDeMesAMenys() {
        servei.registrarSortida("FIX-05", 80);      // falta 10 (20 de 30); PEU-01 falta 5 (15 de 20)

        List<Article> ordenats = servei.articlesSotaMinimOrdenatsPerFalta();

        assertEquals("FIX-05", ordenats.get(0).getCodi());
        assertEquals("PEU-01", ordenats.get(1).getCodi());
    }

    @Test
    void lesUnitatsTotalsSumenTotsElsArticles() {
        assertEquals(155, servei.unitatsTotalsEnEstoc());
        servei.registrarSortida("TAU-18", 5);
        assertEquals(150, servei.unitatsTotalsEnEstoc());
    }
}
