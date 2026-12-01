package org.example;

import java.sql.*;
import java.util.List;

public class Database {
    private static final String URL = "jdbc:sqlite:pokemon.db";

    public Database() {
        //crea tabella se non esiste
        String sql = """
            CREATE TABLE IF NOT EXISTS pokemons (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                type1 TEXT NOT NULL,
                type2 TEXT
            );
            """;
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Errore creazione database: " + e.getMessage());
        }
    }

    public Pokemon findPokemon(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String lowerQuery = query.trim().toLowerCase();

        String sql = "SELECT * FROM pokemons WHERE LOWER(name) = ? OR id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, lowerQuery);

            //si convertire l'input in intero per l'ID
            try {
                pstmt.setInt(2, Integer.parseInt(lowerQuery));
            } catch (NumberFormatException e) {
                pstmt.setInt(2, -1); //se non è un numero, mettiamo un id inesistente
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String t1 = rs.getString("type1");
                String t2 = rs.getString("type2");

                TypeInfo type1Info = new TypeInfo(t1);
                List<Type> types;
                if (t2 != null && !t2.isEmpty()) {
                    TypeInfo type2Info = new TypeInfo(t2);
                    types = List.of(new Type(type1Info), new Type(type2Info));
                } else {
                    types = List.of(new Type(type1Info));
                }

                return new Pokemon(id, name, types);
            }
        } catch (SQLException e) {
            System.err.println("Errore ricerca DB: " + e.getMessage());
        }
        return null;
    }

    public void savePokemon(Pokemon p) {
        String sql = "INSERT OR IGNORE INTO pokemons (id, name, type1, type2) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, p.id());
            pstmt.setString(2, p.name());
            pstmt.setString(3, p.types().get(0).type().name());

            //gestione secondo tipo (se presente)
            if (p.types().size() > 1) {
                pstmt.setString(4, p.types().get(1).type().name());
            } else {
                pstmt.setString(4, null);
            }

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Errore salvataggio DB: " + e.getMessage());
        }
    }
}
