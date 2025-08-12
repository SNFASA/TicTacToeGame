package tictactoegame;

import javax.swing.Timer;
import java.awt.event.*;

public class TimerManager {
    private static Timer timer;
    private static int seconds = 0;

    public static void start() {
        seconds = 0;
        timer = new Timer(1000, e -> seconds++);
        timer.start();
    }

    public static void stop() {
        if (timer != null) timer.stop();
    }

    public static int getTimeElapsed() {
        return seconds;
    }
}