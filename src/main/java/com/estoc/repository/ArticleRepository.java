package com.estoc.repository;

import com.estoc.db.DatabaseException;
import com.estoc.model.Article;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tot l'SQL de la taula article. Rep la Connection de fora perquè
 * el servei pugui decidir quan comença i acaba una transacció.
 */
public class ArticleRepository {

    private final Connection connexio;

    public ArticleRepository(Connection connexio) {
        this.connexio = connexio;
    }

    public void desar(Article article) {
        String sql = "INSERT INTO article (codi, nom, estoc, estoc_minim) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connexio.prepareStatement(sql)) {
            ps.setString(1, article.getCodi());
            ps.setString(2, article.getNom());
            ps.setInt(3, article.getEstoc());
            ps.setInt(4, article.getEstocMinim());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {   // violació de clau primària
                throw new IllegalArgumentException(
                        "Ja existeix un article amb codi " + article.getCodi());
            }
            throw new DatabaseException("Error desant l'article " + article.getCodi(), e);
        }
    }

    public Optional<Article> trobarPerCodi(String codi) {
        String sql = "SELECT codi, nom, estoc, estoc_minim FROM article WHERE codi = ?";
        try (PreparedStatement ps = connexio.prepareStatement(sql)) {
            ps.setString(1, codi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapejar(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error cercant l'article " + codi, e);
        }
    }

    public List<Article> trobarTots() {
        return llegirLlista("SELECT codi, nom, estoc, estoc_minim FROM article ORDER BY codi");
    }

    /** Versió "feta per la base de dades": el filtre és al WHERE. */
    public List<Article> trobarSotaMinim() {
        return llegirLlista("SELECT codi, nom, estoc, estoc_minim FROM article "
                + "WHERE estoc < estoc_minim ORDER BY codi");
    }

    public void actualitzarEstoc(String codi, int nouEstoc) {
        String sql = "UPDATE article SET estoc = ? WHERE codi = ?";
        try (PreparedStatement ps = connexio.prepareStatement(sql)) {
            ps.setInt(1, nouEstoc);
            ps.setString(2, codi);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error actualitzant l'estoc de " + codi, e);
        }
    }

    // ---- privats ----

    private List<Article> llegirLlista(String sql) {
        List<Article> resultat = new ArrayList<>();
        try (PreparedStatement ps = connexio.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(mapejar(rs));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DatabaseException("Error llegint articles", e);
        }
    }

    /** Converteix la fila actual del ResultSet en un objecte Article. */
    private Article mapejar(ResultSet rs) throws SQLException {
        return new Article(
                rs.getString("codi"),
                rs.getString("nom"),
                rs.getInt("estoc"),
                rs.getInt("estoc_minim"));
    }
}
