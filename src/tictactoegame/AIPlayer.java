package tictactoegame;

import java.util.Random;

public class AIPlayer {
    public int[] getBestMove(char[][] board, char botSymbol, char playerSymbol) {
        if (board == null || board.length == 0) {
            return new int[]{0, 0};
        }

        int size = board.length;
        Random rand = new Random();

        // 💥 EASY: play random move
        if (Settings.difficulty.equals("Easy")) {
            while (true) {
                int row = rand.nextInt(size);
                int col = rand.nextInt(size);
                if (board[row][col] == '\0') return new int[]{row, col};
            }
        }

        // 💥 MEDIUM: block player + random (no winning move)
        if (Settings.difficulty.equals("Medium")) {
            // Block player's winning move
            int[] blockingMove = findWinningMove(board, playerSymbol);
            if (blockingMove != null) return blockingMove;

            // else random move
            while (true) {
                int row = rand.nextInt(size);
                int col = rand.nextInt(size);
                if (board[row][col] == '\0') return new int[]{row, col};
            }
        }

        // 💥 HARD: full smart bot (your original code)
        // 1. Check for winning move
        int[] winningMove = findWinningMove(board, botSymbol);
        if (winningMove != null) return winningMove;

        // 2. Block player's winning move
        int[] blockingMove = findWinningMove(board, playerSymbol);
        if (blockingMove != null) return blockingMove;

        // 3. Take center if available
        if (size % 2 == 1) {
            int center = size / 2;
            if (board[center][center] == '\0') return new int[]{center, center};
        }

        // 4. Random move as fallback
        while (true) {
            int row = rand.nextInt(size);
            int col = rand.nextInt(size);
            if (board[row][col] == '\0') return new int[]{row, col};
        }
    }

    private int[] findWinningMove(char[][] board, char symbol) {
        int size = board.length;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == '\0') {
                    board[i][j] = symbol;
                    boolean win = checkWin(board, symbol);
                    board[i][j] = '\0';
                    if (win) return new int[]{i, j};
                }
            }
        }
        return null;
    }

    private boolean checkWin(char[][] board, char symbol) {
        int size = board.length;
        // Check rows and columns
        for (int i = 0; i < size; i++) {
            boolean rowWin = true, colWin = true;
            for (int j = 0; j < size; j++) {
                if (board[i][j] != symbol) rowWin = false;
                if (board[j][i] != symbol) colWin = false;
            }
            if (rowWin || colWin) return true;
        }

        // Check diagonals
        boolean diag1 = true, diag2 = true;
        for (int i = 0; i < size; i++) {
            if (board[i][i] != symbol) diag1 = false;
            if (board[i][size - 1 - i] != symbol) diag2 = false;
        }
        return diag1 || diag2;
    }
}
