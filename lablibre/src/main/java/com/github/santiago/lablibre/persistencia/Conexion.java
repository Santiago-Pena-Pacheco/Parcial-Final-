package com.github.santiago.lablibre.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {

    private static final String URL = valor("LAB_DB_URL",
            "jdbc:mysql://localhost:3306/lablibre?useSSL=false&allowPublicKeyRetrieval=true");
    private static final String USUARIO = valor("LAB_DB_USER", "root");
    private static final String CLAVE = valor("LAB_DB_PASS", "");

    private Conexion() {
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static String valor(String variable, String porDefecto) {
        String v = System.getenv(variable);
        return v == null ? porDefecto : v;
    }
}
