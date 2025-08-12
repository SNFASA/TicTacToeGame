package tictactoegame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Settings.loadSettings();
            StatsManager.loadStats();
            new WelcomeScreen().setVisible(true);
        });
    }
}