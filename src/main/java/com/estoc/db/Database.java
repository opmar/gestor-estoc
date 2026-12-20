package com.estoc.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Sap com connectar-se a H2 i crear les taules.
 * No coneix res d'articles ni de moviments: només la infraestructura.
 */
public class Database {

    private final String url;

    private Database(String url) {
        this.url = url;
    }

    /**
     * Base de dades només en memòria: desapareix en acabar el programa.
     * Cada crida en crea una de nova (nom únic), ideal per als tests.
     * DB_CLOSE_DELAY=-1 evita que s'esborri quan es tanca l'última connexió.
     */
    public static Database enMemoria() {
        return new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    /** Base de dades persistent en un fitxer (crea ruta.mv.db). */
    public static Database enFitxer(String ruta) {
        return new Database("jdbc:h2:file:" + ruta);
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void inicialitzarEsquema() {
        try (Connection connexio = getConnection();
             Statement st = connexio.createStatement()) {

            st.execute("""
                    CREATE TABLE IF NOT EXISTS article (
                        codi        VARCHAR(20)  PRIMARY KEY,
                        nom         VARCHAR(100) NOT NULL,
                        estoc       INT          NOT NULL CHECK (estoc >= 0),
                        estoc_minim INT          NOT NULL CHECK (estoc_minim >= 0)
                    )
                    """);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS moviment (
                        id           BIGINT AUTO_INCREMENT PRIMARY KEY,
                        codi_article VARCHAR(20) NOT NULL,
                        tipus        VARCHAR(10) NOT NULL,
                        quantitat    INT         NOT NULL CHECK (quantitat > 0),
                        data_hora    TIMESTAMP   NOT NULL,
                        FOREIGN KEY (codi_article) REFERENCES article (codi)
                    )
                    """);

        } catch (SQLException e) {
            throw new DatabaseException("No s'ha pogut crear l'esquema", e);
        }
    }
}
