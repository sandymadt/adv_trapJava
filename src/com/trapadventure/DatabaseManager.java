package com.trapadventure;

import java.sql.*;

public class DatabaseManager {
    private Connection conn;

    public DatabaseManager() {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:trapadventure.db");
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS highscores (id INTEGER PRIMARY KEY, name TEXT, score INT)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveScore(String name, int score) {
        try {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO highscores(name, score) VALUES(?, ?)");
            ps.setString(1, name);
            ps.setInt(2, score);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
