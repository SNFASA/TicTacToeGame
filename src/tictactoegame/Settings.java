package tictactoegame;

import java.sql.*;

public class Settings {
    public static boolean trackWins = true;
    public static boolean trackMoves = true;
    public static boolean trackTime = true;
    public static boolean musicOn = true;
    public static boolean playWithBot = true;
    public static int boardSize = 3;
    public static String difficulty = "Medium";

    private static final String DB_URL = "jdbc:mysql://localhost:3307/tictactoe_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    public static void loadSettings() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM tic_tac_toe_settings WHERE id = 1")) {

            if (rs.next()) {
                trackWins = rs.getBoolean("trackWins");
                trackMoves = rs.getBoolean("trackMoves");
                trackTime = rs.getBoolean("trackTime");
                musicOn = rs.getBoolean("musicOn");
                playWithBot = rs.getBoolean("playWithBot");
                boardSize = rs.getInt("boardSize");
                difficulty = rs.getString("difficulty");
            } else {
                saveSettings(); // insert default if no row
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void saveSettings() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(
                     "REPLACE INTO tic_tac_toe_settings " +
                             "(id, trackWins, trackMoves, trackTime, musicOn, playWithBot, boardSize, difficulty) " +
                             "VALUES (1, ?, ?, ?, ?, ?, ?, ?)")) {

            pstmt.setBoolean(1, trackWins);
            pstmt.setBoolean(2, trackMoves);
            pstmt.setBoolean(3, trackTime);
            pstmt.setBoolean(4, musicOn);
            pstmt.setBoolean(5, playWithBot);
            pstmt.setInt(6, boardSize);
            pstmt.setString(7, difficulty);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
