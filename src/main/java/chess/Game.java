package chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Coordinates the rules of chess: turn order, check detection, and move validation.
 * This class remains console-friendly but focuses on correctness and readability for learning purposes.
 */
public final class Game {
    private final Board board;
    private Color activeColor;
    private boolean finished;
    private Color winner;

    /**
     * Creates a new game with a fresh board and the standard initial chess arrangement.
     */
    public Game() {
        this.board = new Board();
        this.activeColor = Color.WHITE;
        setupBoard();
    }

    /**
     * Provides access to the underlying board so callers can display it.
     *
     * @return current {@link Board} state
     */
    public Board board() {
        return board;
    }

    /**
     * Indicates whose turn it is, useful for prompts in the CLI.
     *
     * @return color that must move next
     */
    public Color activeColor() {
        return activeColor;
    }

    /**
     * Describes whether the game reached a terminal state through checkmate or stalemate.
     *
     * @return {@code true} when no further moves are possible
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Notes the winning color when the game concludes; {@code null} indicates a draw.
     *
     * @return victor color or {@code null} for stalemate
     */
    public Color winner() {
        return winner;
    }

    /**
     * Attempts to apply a move expressed in algebraic coordinates, returning a human-friendly result.
     * The board updates only when the move is valid and does not leave the mover in check.
     *
     * @param rawInput text such as "e2 e4"
     * @return {@link MoveOutcome} describing success or an error reason
     */
    public MoveOutcome attemptMove(String rawInput) {
        Objects.requireNonNull(rawInput, "rawInput");
        if (finished) {
            return new MoveOutcome(false, "Game over. Start a new instance to keep playing.");
        }

        Move move;
        try {
            move = Move.parse(rawInput);
        } catch (IllegalArgumentException ex) {
            return new MoveOutcome(false, ex.getMessage());
        }

        Piece moving = board.getPiece(move.from());
        if (moving == null) {
            return new MoveOutcome(false, "No piece at " + move.from().toAlgebraic());
        }
        if (moving.color() != activeColor) {
            return new MoveOutcome(false, "It is " + activeColor + "'s turn.");
        }
        if (move.from().equals(move.to())) {
            return new MoveOutcome(false, "Select a different destination square.");
        }

        Piece target = board.getPiece(move.to());
        if (target != null && target.color() == moving.color()) {
            return new MoveOutcome(false, "Cannot capture your own piece.");
        }

        if (!moving.canMove(move, board)) {
            return new MoveOutcome(false, moving.type() + " cannot move in that pattern.");
        }

        if (wouldExposeKing(move, moving)) {
            return new MoveOutcome(false, "Move would leave your king in check.");
        }

        // Finalize move and update turn state
        board.applyMove(move);
        activeColor = activeColor.opposite();

        // Assess game end conditions after the move
        if (isCheckmate(activeColor)) {
            finished = true;
            winner = activeColor.opposite();
            return new MoveOutcome(true, "Checkmate! " + winner + " wins.");
        }
        if (isStalemate(activeColor)) {
            finished = true;
            winner = null;
            return new MoveOutcome(true, "Stalemate. It's a draw.");
        }
        if (isCheck(activeColor)) {
            return new MoveOutcome(true, "Check against " + activeColor + ".");
        }
        return new MoveOutcome(true, "Move accepted.");
    }

    /**
     * Initializes the board with the standard chess opening position.
     */
    private void setupBoard() {
        // Place pawns
        for (int file = 0; file < 8; file++) {
            board.setPiece(new Position(file, 1), new Pawn(Color.WHITE));
            board.setPiece(new Position(file, 6), new Pawn(Color.BLACK));
        }

        // Place rooks
        board.setPiece(new Position(0, 0), new Rook(Color.WHITE));
        board.setPiece(new Position(7, 0), new Rook(Color.WHITE));
        board.setPiece(new Position(0, 7), new Rook(Color.BLACK));
        board.setPiece(new Position(7, 7), new Rook(Color.BLACK));

        // Place knights
        board.setPiece(new Position(1, 0), new Knight(Color.WHITE));
        board.setPiece(new Position(6, 0), new Knight(Color.WHITE));
        board.setPiece(new Position(1, 7), new Knight(Color.BLACK));
        board.setPiece(new Position(6, 7), new Knight(Color.BLACK));

        // Place bishops
        board.setPiece(new Position(2, 0), new Bishop(Color.WHITE));
        board.setPiece(new Position(5, 0), new Bishop(Color.WHITE));
        board.setPiece(new Position(2, 7), new Bishop(Color.BLACK));
        board.setPiece(new Position(5, 7), new Bishop(Color.BLACK));

        // Place queens
        board.setPiece(new Position(3, 0), new Queen(Color.WHITE));
        board.setPiece(new Position(3, 7), new Queen(Color.BLACK));

        // Place kings
        board.setPiece(new Position(4, 0), new King(Color.WHITE));
        board.setPiece(new Position(4, 7), new King(Color.BLACK));
    }

    /**
     * Tests whether the active side would expose its own king by making the provided move.
     * This function temporarily applies the move, checks for check, then restores the board.
     *
     * @param move   the candidate move
     * @param moving the piece attempting to move
     * @return {@code true} when the king would become or remain in check
     */
    private boolean wouldExposeKing(Move move, Piece moving) {
        Piece captured = board.applyMove(move);
        boolean inCheck = isCheck(moving.color());
        // revert
        board.setPiece(move.from(), moving);
        board.setPiece(move.to(), captured);
        return inCheck;
    }

    /**
     * Determines whether the specified color's king is under attack by any opposing piece.
     *
     * @param color color to evaluate
     * @return {@code true} when the color is in check
     */
    private boolean isCheck(Color color) {
        Position kingPosition = findKing(color);
        if (kingPosition == null) {
            return false;
        }
        return isSquareAttacked(kingPosition, color.opposite());
    }

    /**
     * Discovers the coordinates of the king for the given color.
     *
     * @param color owner of the king
     * @return king position or {@code null} if somehow missing
     */
    private Position findKing(Color color) {
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position pos = new Position(file, rank);
                Piece piece = board.getPiece(pos);
                if (piece instanceof King king && king.color() == color) {
                    return pos;
                }
            }
        }
        return null;
    }

    /**
     * Checks if a square is threatened by any piece of the given attacker color.
     * The method inspects every opposing piece and reuses their movement rules for attack patterns.
     *
     * @param square   target square
     * @param attacker color applying pressure
     * @return {@code true} when at least one opposing piece could capture on that square
     */
    private boolean isSquareAttacked(Position square, Color attacker) {
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(file, rank);
                Piece piece = board.getPiece(from);
                if (piece == null || piece.color() != attacker) {
                    continue;
                }
                Move potential = new Move(from, square);
                if (piece.canMove(potential, board)) {
                    Piece target = board.getPiece(square);
                    if (target == null || target.color() != attacker) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Determines whether the side to move has any legal moves when already in check.
     *
     * @param color player to evaluate
     * @return {@code true} when the player is in checkmate
     */
    private boolean isCheckmate(Color color) {
        return isCheck(color) && !hasLegalMoves(color);
    }

    /**
     * Determines whether the side to move has no legal moves but is not currently in check.
     *
     * @param color player to evaluate
     * @return {@code true} for stalemate positions
     */
    private boolean isStalemate(Color color) {
        return !isCheck(color) && !hasLegalMoves(color);
    }

    /**
     * Enumerates all legal moves for the given color and reports if at least one exists.
     *
     * @param color player to examine
     * @return {@code true} when any legal move is available
     */
    private boolean hasLegalMoves(Color color) {
        return !legalMoves(color).isEmpty();
    }

    /**
     * Generates every legal move for a color by testing each square on the board.
     * This is intentionally exhaustive for clarity rather than raw performance.
     *
     * @param color player whose moves should be listed
     * @return list of legal {@link Move}s
     */
    public List<Move> legalMoves(Color color) {
        List<Move> moves = new ArrayList<>();
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(file, rank);
                Piece piece = board.getPiece(from);
                if (piece == null || piece.color() != color) {
                    continue;
                }
                for (int targetRank = 0; targetRank < 8; targetRank++) {
                    for (int targetFile = 0; targetFile < 8; targetFile++) {
                        Position to = new Position(targetFile, targetRank);
                        if (from.equals(to)) {
                            continue;
                        }
                        Move candidate = new Move(from, to);
                        Piece destinationPiece = board.getPiece(to);
                        if (destinationPiece != null && destinationPiece.color() == color) {
                            continue;
                        }
                        if (!piece.canMove(candidate, board)) {
                            continue;
                        }
                        Piece captured = board.applyMove(candidate);
                        boolean leavesInCheck = isCheck(color);
                        board.setPiece(from, piece);
                        board.setPiece(to, captured);
                        if (!leavesInCheck) {
                            moves.add(candidate);
                        }
                    }
                }
            }
        }
        return moves;
    }

    /**
     * Records the outcome of a move attempt so the CLI can communicate success or failure cleanly.
     *
     * @param success whether the move was applied
     * @param message explanation or status update
     */
    public record MoveOutcome(boolean success, String message) { }
}
