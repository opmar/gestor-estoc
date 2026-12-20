package com.estoc.service;

import com.estoc.db.Database;
import com.estoc.db.DatabaseException;
import com.estoc.model.Article;
import com.estoc.model.ArticleNoTrobatException;
import com.estoc.model.Moviment;
import com.estoc.model.TipusMoviment;
import com.estoc.model.TotalSortides;
import com.estoc.repository.ArticleRepository;
import com.estoc.repository.MovimentRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Les operacions de negoci. Aquí es decideix què és una transacció:
 * actualitzar l'estoc i registrar el moviment s'han de fer JUNTS o no fer-se.
 */
public class EstocService {

    private final Database database;

    public EstocService(Database database) {
        this.database = database;
    }

    // ================= Operacions que escriuen =================

    public void donarDAlta(Article article) {
        try (Connection connexio = database.getConnection()) {
            new ArticleRepository(connexio).desar(article);
        } catch (SQLException e) {
            throw new DatabaseException("Error de connexió", e);
        }
    }

    public void registrarEntrada(String codi, int quantitat) {
        registrarMoviment(codi, TipusMoviment.ENTRADA, quantitat);
    }

    public void registrarSortida(String codi, int quantitat) {
        registrarMoviment(codi, TipusMoviment.SORTIDA, quantitat);
    }

    private void registrarMoviment(String codi, TipusMoviment tipus, int quantitat) {
        try (Connection connexio = database.getConnection()) {
            connexio.setAutoCommit(false);          // comença la transacció
            try {
                ArticleRepository articles = new ArticleRepository(connexio);
                MovimentRepository moviments = new MovimentRepository(connexio);

                Article article = articles.trobarPerCodi(codi)
                        .orElseThrow(() -> new ArticleNoTrobatException(codi));

                switch (tipus) {                    // la regla de negoci viu a Article
                    case ENTRADA -> article.afegirEstoc(quantitat);
                    case SORTIDA -> article.treureEstoc(quantitat);
                }

                articles.actualitzarEstoc(codi, article.getEstoc());
                moviments.desar(Moviment.nou(codi, tipus, quantitat));

                connexio.commit();                  // tot ha anat bé: es confirma
            } catch (RuntimeException e) {
                connexio.rollback();                // alguna cosa ha fallat: es desfà tot
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error registrant el moviment de " + codi, e);
        }
    }

    // ================= Operacions que només llegeixen =================

    public List<Article> llistarArticles() {
        return llegir(c -> new ArticleRepository(c).trobarTots());
    }

    public List<Moviment> historial(String codi) {
        return llegir(c -> new MovimentRepository(c).trobarPerArticle(codi));
    }

    public List<TotalSortides> totalSortidesPerArticle() {
        return llegir(c -> new MovimentRepository(c).totalSortidesPerArticle());
    }

    public List<TotalSortides> articlesAmbSortidesAlMenys(long minim) {
        return llegir(c -> new MovimentRepository(c).articlesAmbSortidesAlMenys(minim));
    }

    /** Alertes d'estoc calculades per SQL (WHERE estoc < estoc_minim). */
    public List<Article> articlesSotaMinim() {
        return llegir(c -> new ArticleRepository(c).trobarSotaMinim());
    }

    // ---- Informes fets amb streams de Java sobre les dades ja carregades ----

    /** Alertes d'estoc, primer els que tenen més falta. Mateix filtre que la de SQL, fet a Java. */
    public List<Article> articlesSotaMinimOrdenatsPerFalta() {
        return llistarArticles().stream()
                .filter(Article::estaSotaMinim)
                .sorted(Comparator.comparingInt((Article a) -> a.getEstoc() - a.getEstocMinim()))
                .toList();
    }

    public int unitatsTotalsEnEstoc() {
        return llistarArticles().stream()
                .mapToInt(Article::getEstoc)
                .sum();
    }

    // ---- ajuda privada ----

    /** Obre una connexió, hi executa la consulta i la tanca (try-with-resources). */
    private <T> T llegir(Function<Connection, T> consulta) {
        try (Connection connexio = database.getConnection()) {
            return consulta.apply(connexio);
        } catch (SQLException e) {
            throw new DatabaseException("Error de connexió", e);
        }
    }
}
