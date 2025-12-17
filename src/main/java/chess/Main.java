package chess;

import java.util.Scanner;

/**
 * Entry point for the console-based chess tutor. The loop prints the board, prompts for moves,
 * and relays validation messages from the {@link Game}. Commands include:
 * <ul>
 *   <li><strong>help</strong> – shows available commands</li>
 *   <li><strong>legal</strong> – lists all legal moves for the active player</li>
 *   <li><strong>quit</strong> – exits the application</li>
 *   <li><strong>move</strong> – enter as "e2 e4"</li>
 * </ul>
 */
public final class Main {

    /**
     * Starts the game loop, reading from standard input and delegating rule enforcement to {@link Game}.
     * The method keeps running until the player types "quit" or the game finishes via checkmate/stalemate.
     *
     * @param args ignored command-line arguments
     */
    public static void main(String[] args) {
        Game game = new Game();
        System.out.println("Java 25 Chess Tutor — enter moves like 'e2 e4' or type 'help'.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println(game.board().render());

                if (game.isFinished()) {
                    String ending = game.winner() == null ? "Draw!" : game.winner() + " wins!";
                    System.out.println(ending);
                    break;
                }

                System.out.print(game.activeColor() + " to move > ");
                String line = scanner.nextLine().trim();

                if (line.equalsIgnoreCase("quit")) {
                    System.out.println("Goodbye!");
                    break;
                }
                if (line.equalsIgnoreCase("help")) {
                    printHelp();
                    continue;
                }
                if (line.equalsIgnoreCase("legal")) {
                    printLegalMoves(game);
                    continue;
                }

                Game.MoveOutcome outcome = game.attemptMove(line);
                System.out.println(outcome.message());
            }
        }
    }

    /**
     * Displays basic usage tips so players know the command vocabulary.
     */
    private static void printHelp() {
        System.out.println("Commands:\n" +
                "  help  - show this menu\n" +
                "  legal - list all legal moves for the current player\n" +
                "  quit  - exit the game\n" +
                "  move  - type coordinates like 'e2 e4' to move a piece");
    }

    /**
     * Lists every legal move for the active player in algebraic coordinate pairs.
     * This leverages the engine to reinforce which moves are currently available.
     *
     * @param game active {@link Game} instance
     */
    private static void printLegalMoves(Game game) {
        var moves = game.legalMoves(game.activeColor());
        if (moves.isEmpty()) {
            System.out.println("No legal moves.");
            return;
        }
        System.out.println("Legal moves (" + moves.size() + "): ");
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < moves.size(); i++) {
            Move move = moves.get(i);
            line.append(move.from().toAlgebraic()).append(" ").append(move.to().toAlgebraic());
            if (i < moves.size() - 1) {
                line.append(", ");
            }
            if (line.length() > 80) {
                System.out.println(line);
                line.setLength(0);
            }
        }
        if (!line.isEmpty()) {
            System.out.println(line);
        }
    }
}
