package com.estoc.db;

/**
 * Embolcalla les SQLException (checked) en una excepció unchecked,
 * per no haver de propagar "throws SQLException" per tot el programa.
 */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String missatge, Throwable causa) {
        super(missatge, causa);
    }
}
