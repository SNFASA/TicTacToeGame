package tictactoegame;

import javazoom.jl.player.Player; 
import java.io.InputStream;

public class MusicPlayer {
    private static Player player;
    private static Thread musicThread;
    private static boolean isPlaying = false;

    public static void startMusic() {
        if (isPlaying) return;
        
        stopMusic();
        musicThread = new Thread(() -> {
            try {
                isPlaying = true;
                InputStream fis = MusicPlayer.class.getResourceAsStream("/assets/background.mp3");
                player = new Player(fis);
                player.play();
            } catch (Exception e) {
                System.out.println("Error playing music: " + e.getMessage());
            } finally {
                isPlaying = false;
            }
        });
        musicThread.start();
    }

    public static void stopMusic() {
        try {
            if (player != null) {
                player.close();
                player = null;
            }
            if (musicThread != null) {
                musicThread.interrupt();
                musicThread = null;
            }
        } catch (Exception e) {
            System.out.println("Error stopping music: " + e.getMessage());
        } finally {
            isPlaying = false;
        }
    }
}
