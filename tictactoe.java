import java.util.*;

/**
 * TicTacToe.java
 * Simple console Tic-Tac-Toe game in Java.
 * Features:
 *  - 2-player local mode
 *  - Single-player vs computer (Random or Unbeatable Minimax)
 *
 * Compile:
 *   javac TicTacToe.java
 * Run:
 *   java TicTacToe
 *
 * Author: ChatGPT (example)
 */

public class TicTacToe {
    public static final char EMPTY = ' ';
    public static final char X = 'X';
    public static final char O = 'O';

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Tic Tac Toe ===");
        while (true) {
            System.out.println("\nChoose mode:");
            System.out.println("1. Two-player (Local)");
            System.out.println("2. Single-player vs Computer (Random)");
            System.out.println("3. Single-player vs Computer (Unbeatable - Minimax)");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            int choice = readInt(sc);
            if (choice == 0) {
                System.out.println("Goodbye!");
                break;
            }
            Board board = new Board();
            if (choice == 1) {
                playTwoPlayer(sc, board);
            } else if (choice == 2) {
                playSinglePlayer(sc, board, false);
            } else if (choice == 3) {
                playSinglePlayer(sc, board, true);
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        sc.close();
    }

    // ---------- Game modes ----------
    private static void playTwoPlayer(Scanner sc, Board board) {
        char current = X;
        while (true) {
            board.printBoard();
            System.out.println("Player " + current + "'s turn.");
            int move = askMove(sc, board);
            board.makeMove(move, current);
            char result = board.checkResult();
            if (result != '?') {
                board.printBoard();
                announce(result);
                return;
            }
            current = (current == X) ? O : X;
        }
    }

    private static void playSinglePlayer(Scanner sc, Board board, boolean unbeatable) {
        System.out.println("Do you want to play as X (first) or O (second)? (X/O): ");
        char human;
        while (true) {
            String s = sc.next().trim().toUpperCase();
            if (s.equals("X") || s.equals("O")) {
                human = s.charAt(0);
                break;
            } else {
                System.out.print("Enter X or O: ");
            }
        }
        char computer = (human == X) ? O : X;
        char current = X; // X always starts
        AIPlayer ai = new AIPlayer(computer, human, unbeatable);
        while (true) {
            board.printBoard();
            if (current == human) {
                System.out.println("Your turn (" + human + ").");
                int move = askMove(sc, board);
                board.makeMove(move, human);
            } else {
                System.out.println("Computer's turn (" + computer + "). Thinking...");
                int move = ai.chooseMove(new Board(board)); // pass a copy
                System.out.println("Computer chooses position: " + move);
                board.makeMove(move, computer);
            }
            char result = board.checkResult();
            if (result != '?') {
                board.printBoard();
                announce(result);
                return;
            }
            current = (current == X) ? O : X;
        }
    }

    // ---------- Helpers ----------
    private static int askMove(Scanner sc, Board board) {
        while (true) {
            System.out.print("Enter position (1-9): ");
            int pos = readInt(sc);
            if (pos >= 1 && pos <= 9 && board.isEmpty(pos)) {
                return pos;
            } else {
                System.out.println("Invalid move. Try again.");
            }
        }
    }

    private static void announce(char result) {
        if (result == 'D') {
            System.out.println("It's a draw!");
        } else {
            System.out.println("Player " + result + " wins!");
        }
    }

    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            sc.next(); // discard
            System.out.print("Please enter a number: ");
        }
        return sc.nextInt();
    }
}

// ---------- Board class ----------
class Board {
    private char[] cells; // 1..9 used, index 0 unused to simplify mapping

    public Board() {
        cells = new char[10];
        for (int i = 1; i <= 9; i++) cells[i] = TicTacToe.EMPTY;
    }

    // Copy constructor
    public Board(Board other) {
        this.cells = Arrays.copyOf(other.cells, other.cells.length);
    }

    public boolean isEmpty(int pos) {
        return cells[pos] == TicTacToe.EMPTY;
    }

    public boolean makeMove(int pos, char player) {
        if (pos < 1 || pos > 9 || cells[pos] != TicTacToe.EMPTY) return false;
        cells[pos] = player;
        return true;
    }

    public List<Integer> availableMoves() {
        List<Integer> moves = new ArrayList<>();
        for (int i = 1; i <= 9; i++) if (cells[i] == TicTacToe.EMPTY) moves.add(i);
        return moves;
    }

    // Returns 'X' or 'O' if someone wins, 'D' for draw, '?' for game ongoing
    public char checkResult() {
        int[][] wins = {
            {1,2,3},{4,5,6},{7,8,9}, // rows
            {1,4,7},{2,5,8},{3,6,9}, // cols
            {1,5,9},{3,5,7}          // diagonals
        };
        for (int[] w : wins) {
            if (cells[w[0]] != TicTacToe.EMPTY &&
                cells[w[0]] == cells[w[1]] &&
                cells[w[1]] == cells[w[2]]) {
                return cells[w[0]];
            }
        }
        // draw?
        boolean anyEmpty = false;
        for (int i = 1; i <= 9; i++) if (cells[i] == TicTacToe.EMPTY) { anyEmpty = true; break; }
        if (!anyEmpty) return 'D';
        return '?';
    }

    public void printBoard() {
        System.out.println();
        System.out.println(" " + display(1) + " | " + display(2) + " | " + display(3));
        System.out.println("---+---+---");
        System.out.println(" " + display(4) + " | " + display(5) + " | " + display(6));
        System.out.println("---+---+---");
        System.out.println(" " + display(7) + " | " + display(8) + " | " + display(9));
        System.out.println();
        System.out.println("Positions:");
        System.out.println(" 1 | 2 | 3 ");
        System.out.println("---+---+---");
        System.out.println(" 4 | 5 | 6 ");
        System.out.println("---+---+---");
        System.out.println(" 7 | 8 | 9 ");
    }

    private char display(int pos) {
        return cells[pos] == TicTacToe.EMPTY ? (char)('0' + pos) : cells[pos];
    }

    // For AI/minimax: returns copy after making move
    public Board afterMove(int pos, char player) {
        Board b = new Board(this);
        b.makeMove(pos, player);
        return b;
    }
}

// ---------- AIPlayer class ----------
class AIPlayer {
    private char aiPlayer;
    private char humanPlayer;
    private boolean useMinimax;
    private Random rnd = new Random();

    public AIPlayer(char aiPlayer, char humanPlayer, boolean useMinimax) {
        this.aiPlayer = aiPlayer;
        this.humanPlayer = humanPlayer;
        this.useMinimax = useMinimax;
    }

    // chooseMove: returns position 1..9
    public int chooseMove(Board board) {
        if (!useMinimax) {
            // pick a random available move
            List<Integer> avail = board.availableMoves();
            return avail.get(rnd.nextInt(avail.size()));
        } else {
            // Minimax search
            int bestScore = Integer.MIN_VALUE;
            int bestMove = -1;
            for (int move : board.availableMoves()) {
                Board next = board.afterMove(move, aiPlayer);
                int score = minimax(next, false);
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
            }
            // fallback
            if (bestMove == -1) {
                List<Integer> avail = board.availableMoves();
                return avail.get(0);
            }
            return bestMove;
        }
    }

    // Minimax returns score from AI perspective
    private int minimax(Board board, boolean isAiTurn) {
        char result = board.checkResult();
        if (result != '?') {
            if (result == aiPlayer) return +10;
            if (result == humanPlayer) return -10;
            return 0; // draw
        }
        if (isAiTurn) {
            int best = Integer.MIN_VALUE;
            for (int m : board.availableMoves()) {
                int score = minimax(board.afterMove(m, aiPlayer), false);
                best = Math.max(best, score);
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int m : board.availableMoves()) {
                int score = minimax(board.afterMove(m, humanPlayer), true);
                best = Math.min(best, score);
            }
            return best;
        }
    }
}
