package com.orlando.taqus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class BDConexion {
    private final String cnxStr="jdbc:sqlite:/C:/BD_SQLite/Tacos_Taqus.db";
    private Connection cnx=null;

    public Connection conectar() {
        try {
            Class.forName("org.sqlite.JDBC");
            cnx=DriverManager.getConnection(cnxStr);
            try (Statement cmd = cnx.createStatement()) {
                cmd.execute("PRAGMA foreign_keys = ON;");
            }
            System.out.println("Conexion establecida");
        } catch (ClassNotFoundException | SQLException ex) {
            System.out.println("Error de conexion: "+ex.getMessage());
        }
        return cnx;
    }
    
    
    public void desconectar() {
        try {
            if (cnx!=null && !cnx.isClosed()) {
                cnx.close();
                System.out.println("Conexion cerrada");
            }
        } catch (SQLException ex) {
            System.out.println("Error al cerrar conexion "+ ex.getMessage());
        }
    }
    
    
}