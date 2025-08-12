package tictactoegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GameBoard extends JFrame {
    private JButton[][] buttons;
    private char[][] board;
    private boolean playerTurn = true;
    private int boardSize;
    private boolean isMultiplayer = false;

    private JLabel turnLabel;
    private JLabel timerLabel;
    private JLabel spotsLabel;
    private JLabel winsLabel;

    public GameBoard() {
        Settings.loadSettings();
        StatsManager.loadStats();
        this.isMultiplayer = !Settings.playWithBot;
        this.boardSize = Settings.boardSize;

        initializeUI();
        if (Settings.musicOn) MusicPlayer.startMusic();
        TimerManager.start();
    }

    private void initializeUI() {
        board = new char[boardSize][boardSize];
        buttons = new JButton[boardSize][boardSize];

        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(600, 600);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MusicPlayer.stopMusic();
                TimerManager.stop();
            }
        });

        createMenuBar();
        createStatusPanel();
        createBoard();
        setVisible(true);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem homeItem = new JMenuItem("Home");
        homeItem.addActionListener(e -> {
            dispose();
            new WelcomeScreen().setVisible(true);
        });

        JMenuItem settingsItem = new JMenuItem("Settings");
        settingsItem.addActionListener(e -> new SettingsDialog(this).setVisible(true));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        gameMenu.add(homeItem);
        gameMenu.add(settingsItem);
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private JLabel createIconLabel(String iconName, String text) {
        ImageIcon icon = null;
        try {
            java.net.URL imageURL = getClass().getResource("/" + iconName);
            if (imageURL != null) {
                Image img = new ImageIcon(imageURL).getImage();
                Image scaledImg = img.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                icon = new ImageIcon(scaledImg);
            } else {
                System.out.println("Icon not found:" + iconName);
            }
        } catch (Exception e) {
            System.out.println("Could not load icon: " + iconName);
        }
        JLabel label = new JLabel(text, icon, SwingConstants.LEFT);
        label.setHorizontalTextPosition(SwingConstants.RIGHT);
        label.setIconTextGap(5);
        return label;
    }

    private void createStatusPanel() {
        JPanel statusPanel = new JPanel(new GridLayout(1, 4));

        turnLabel = new JLabel(isMultiplayer ? "Player 1's Turn (X)" : "Your Turn (X)");
        timerLabel = createIconLabel("timer.png", "Time: 0");
        spotsLabel = createIconLabel("spots.png", "Spots: 0");
        winsLabel = createIconLabel("trophy.png",
                String.format("%s-%d %s-%d",
                        isMultiplayer ? "P1" : "You", StatsManager.playerWins,
                        isMultiplayer ? "P2" : "Bot", StatsManager.botWins));

        statusPanel.add(turnLabel);
        statusPanel.add(timerLabel);
        statusPanel.add(spotsLabel);
        statusPanel.add(winsLabel);

        add(statusPanel, BorderLayout.NORTH);
    }

    private void createBoard() {
        JPanel panel = new JPanel(new GridLayout(boardSize, boardSize));
        Font font = new Font("Arial", Font.BOLD, 60 - boardSize * 5);

        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                JButton btn = new JButton("");
                btn.setFont(font);
                final int row = i, col = j;
                btn.addActionListener(e -> handleMove(row, col));
                buttons[i][j] = btn;
                panel.add(btn);
            }
        }
        add(panel, BorderLayout.CENTER);
    }

    private void handleMove(int row, int col) {
        if (board[row][col] != '\0') return;

        char currentPlayerSymbol = playerTurn ? 'X' : 'O';
        buttons[row][col].setText(String.valueOf(currentPlayerSymbol));
        board[row][col] = currentPlayerSymbol;

        if (Settings.trackMoves) {
            StatsManager.moveCount++;
            updateStatusPanel();
        }

        List<int[]> winningLine = checkWin(currentPlayerSymbol);
        if (winningLine != null) {
            boolean isWin = playerTurn;
            highlightWinningLine(winningLine, isWin ? Color.GREEN : Color.PINK);
            gameOver(playerTurn ?
                    (isMultiplayer ? "Player 1 (X)" : "You (X)") :
                    (isMultiplayer ? "Player 2 (O)" : "Bot (O)"));
            return;
        }

        if (isBoardFull()) {
            gameOver("Draw");
            return;
        }

        playerTurn = !playerTurn;
        updateTurnIndicator();

        if (!playerTurn && !isMultiplayer) {
            new Thread(() -> {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                }
                SwingUtilities.invokeLater(this::botMove);
            }).start();
        }
    }

    private void botMove() {
        AIPlayer ai = new AIPlayer();
        int[] move = ai.getBestMove(board, 'O', 'X');
        if (move != null) handleMove(move[0], move[1]);
    }

    private void updateTurnIndicator() {
        String turnText = isMultiplayer ?
                (playerTurn ? "Player 1's Turn (X)" : "Player 2's Turn (O)") :
                (playerTurn ? "Your Turn (X)" : "Bot's Turn (O)");
        turnLabel.setText(turnText);
    }

    private void updateStatusPanel() {
        timerLabel.setText("Time: " + TimerManager.getTimeElapsed());
        spotsLabel.setText("Spots: " + StatsManager.moveCount);
        winsLabel.setText(String.format("%s-%d %s-%d",
                isMultiplayer ? "P1" : "You", StatsManager.playerWins,
                isMultiplayer ? "P2" : "Bot", StatsManager.botWins));
    }

    private boolean isBoardFull() {
        for (char[] row : board) {
            for (char cell : row) {
                if (cell == '\0') return false;
            }
        }
        return true;
    }

    private List<int[]> checkWin(char symbol) {
        List<int[]> line = new ArrayList<>();

        // Check rows and columns
        for (int i = 0; i < boardSize; i++) {
            // Check row
            line.clear();
            for (int j = 0; j < boardSize; j++) {
                if (board[i][j] == symbol) {
                    line.add(new int[]{i, j});
                } else {
                    break;
                }
            }
            if (line.size() == boardSize) return new ArrayList<>(line);

            // Check column
            line.clear();
            for (int j = 0; j < boardSize; j++) {
                if (board[j][i] == symbol) {
                    line.add(new int[]{j, i});
                } else {
                    break;
                }
            }
            if (line.size() == boardSize) return new ArrayList<>(line);
        }

        // Check diagonal top-left to bottom-right
        line.clear();
        for (int i = 0; i < boardSize; i++) {
            if (board[i][i] == symbol) {
                line.add(new int[]{i, i});
            } else {
                break;
            }
        }
        if (line.size() == boardSize) return new ArrayList<>(line);

        // Check diagonal top-right to bottom-left
        line.clear();
        for (int i = 0; i < boardSize; i++) {
            if (board[i][boardSize - 1 - i] == symbol) {
                line.add(new int[]{i, boardSize - 1 - i});
            } else {
                break;
            }
        }
        if (line.size() == boardSize) return new ArrayList<>(line);

        return null;
    }

    private void highlightWinningLine(List<int[]> winningLine, Color color) {
        for (int[] pos : winningLine) {
            int row = pos[0];
            int col = pos[1];
            buttons[row][col].setBackground(color);
        }
    }

    private void gameOver(String winner) {
        TimerManager.stop();

        if (Settings.trackWins) {
            if (winner.contains("1") || winner.contains("You")) StatsManager.playerWins++;
            else if (winner.contains("2") || winner.contains("Bot")) StatsManager.botWins++;
        }
        if (Settings.trackTime) StatsManager.totalTime += TimerManager.getTimeElapsed();

        StatsManager.saveStats();
        MusicPlayer.stopMusic();

        Object[] options = {"Play Again", "Main Menu"};
        int choice = JOptionPane.showOptionDialog(this,
                winner.equals("Draw") ? "It's a Draw!" : winner + " wins!",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new GameBoard().setVisible(true);
        } else if (choice == JOptionPane.NO_OPTION) {
            dispose();
            new WelcomeScreen().setVisible(true);
        }
    }
}
