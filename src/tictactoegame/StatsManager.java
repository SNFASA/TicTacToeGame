package tictactoegame;

import java.io.*;

public class StatsManager {
    public static int playerWins = 0;
    public static int botWins = 0;
    public static int moveCount = 0;
    public static long totalTime = 0;
    
    private static final String STATS_FILE = "tictactoe_stats.properties";

    public static void loadStats() {
        try (InputStream input = new FileInputStream(STATS_FILE)) {
            java.util.Properties prop = new java.util.Properties();
            prop.load(input);
            
            playerWins = Integer.parseInt(prop.getProperty("playerWins", "0"));
            botWins = Integer.parseInt(prop.getProperty("botWins", "0"));
            moveCount = Integer.parseInt(prop.getProperty("moveCount", "0"));
            totalTime = Long.parseLong(prop.getProperty("totalTime", "0"));
        } catch (IOException ex) {
            // Use defaults if file doesn't exist
        }
    }

    public static void saveStats() {
        try (OutputStream output = new FileOutputStream(STATS_FILE)) {
            java.util.Properties prop = new java.util.Properties();
            
            prop.setProperty("playerWins", String.valueOf(playerWins));
            prop.setProperty("botWins", String.valueOf(botWins));
            prop.setProperty("moveCount", String.valueOf(moveCount));
            prop.setProperty("totalTime", String.valueOf(totalTime));
            
            prop.store(output, "Tic Tac Toe Statistics");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}