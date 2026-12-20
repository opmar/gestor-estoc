package com.estoc.repository;

import com.estoc.db.DatabaseException;
import com.estoc.model.Moviment;
import com.estoc.model.TipusMoviment;
import com.estoc.model.TotalSortides;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Tot l'SQL de la taula moviment, incloses les consultes amb JOIN i GROUP BY. */
public class MovimentRepository {

    // LEFT JOIN: surten també els articles que no han tingut cap sortida (total 0).
    // La condició tipus = 'SORTIDA' va dins l'ON (no al WHERE) perquè, si anés al
    // WHERE, descartaria precisament les files sense moviments i seria un INNER JOIN.
    private static final String SQL_TOTAL_SORTIDES = """
            SELECT a.codi, a.nom, COALESCE(SUM(m.quantitat), 0) AS total
            FROM article a
            LEFT JOIN moviment m ON m.codi_article = a.codi AND m.tipus = 'SORTIDA'
            GROUP BY a.codi, a.nom
            """;

    private final Connection connexio;

    public MovimentRepository(Connection connexio) {
        this.connexio = connexio;
    }

    /** Desa el moviment i retorna una còpia amb l'id que ha assignat la base de dades. */
    public Moviment desar(Moviment moviment) {
        String sql = "INSERT INTO moviment (codi_article, tipus, quantitat, data_hora) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexio.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, moviment.codiArticle());
            ps.setString(2, moviment.tipus().name());
            ps.setInt(3, moviment.quantitat());
            ps.setTimestamp(4, Timestamp.valueOf(moviment.data()));
            ps.executeUpdate();

            try (ResultSet claus = ps.getGeneratedKeys()) {
                claus.next();
                return new Moviment(claus.getLong(1), moviment.codiArticle(),
                        moviment.tipus(), moviment.quantitat(), moviment.data());
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error desant el moviment", e);
        }
    }

    public List<Moviment> trobarPerArticle(String codiArticle) {
        String sql = "SELECT id, codi_article, tipus, quantitat, data_hora "
                + "FROM moviment WHERE codi_article = ? ORDER BY id";
        List<Moviment> resultat = new ArrayList<>();
        try (PreparedStatement ps = connexio.prepareStatement(sql)) {
            ps.setString(1, codiArticle);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new Moviment(
                            rs.getLong("id"),
                            rs.getString("codi_article"),
                            TipusMoviment.valueOf(rs.getString("tipus")),
                            rs.getInt("quantitat"),
                            rs.getTimestamp("data_hora").toLocalDateTime()));
                }
            }
            return resultat;
        } catch (SQLException e) {
            throw new DatabaseException("Error llegint els moviments de " + codiArticle, e);
        }
    }

    /** Total d'unitats que han sortit de cada article, de més a menys. */
    public List<TotalSortides> totalSortidesPerArticle() {
        String sql = SQL_TOTAL_SORTIDES + " ORDER BY total DESC, a.codi";
        try (PreparedStatement ps = connexio.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return llegirTotals(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Error calculant el total de sortides", e);
        }
    }

    /**
     * Igual que l'anterior, però només els articles amb com a mínim 'minim' unitats
     * sortides. HAVING filtra grups ja agregats; WHERE filtra files abans d'agrupar.
     */
    public List<TotalSortides> articlesAmbSortidesAlMenys(long minim) {
        String sql = SQL_TOTAL_SORTIDES
                + " HAVING COALESCE(SUM(m.quantitat), 0) >= ? ORDER BY total DESC, a.codi";
        try (PreparedStatement ps = connexio.prepareStatement(sql)) {
            ps.setLong(1, minim);
            try (ResultSet rs = ps.executeQuery()) {
                return llegirTotals(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error calculant els articles més sortits", e);
        }
    }

    private List<TotalSortides> llegirTotals(ResultSet rs) throws SQLException {
        List<TotalSortides> resultat = new ArrayList<>();
        while (rs.next()) {
            resultat.add(new TotalSortides(
                    rs.getString("codi"), rs.getString("nom"), rs.getLong("total")));
        }
        return resultat;
    }
}
