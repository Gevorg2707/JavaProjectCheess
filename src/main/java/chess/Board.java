package chess;

import java.util.Arrays;
import java.util.Objects;

/**
 * Mutable 8x8 board that stores piece placement and assists with movement validation.
 */
public final class Board {
    private final Piece[][] squares = new Piece[8][8];

    /**
     * Creates a fresh board filled with {@code null} values; population happens elsewhere.
     */
    public Board() {
        // Intentionally empty; array already initialized to nulls.
    }

    /**
     * Retrieves the piece at a given coordinate, or {@code null} when the square is empty.
     *
     * @param position board coordinate
     * @return piece occupying the square or {@code null}
     */
    public Piece getPiece(Position position) {
        Objects.requireNonNull(position, "position");
        return squares[position.rank()][position.file()];
    }

    /**
     * Places a piece onto the board without additional validation, enabling simple setup and simulation.
     *
     * @param position destination coordinate
     * @param piece    piece to place (or {@code null} to clear)
     */
    public void setPiece(Position position, Piece piece) {
        Objects.requireNonNull(position, "position");
        squares[position.rank()][position.file()] = piece;
    }

    /**
     * Checks whether a square contains no piece.
     *
     * @param position location to inspect
     * @return {@code true} when no piece occupies the square
     */
    public boolean isEmpty(Position position) {
        return getPiece(position) == null;
    }

    /**
     * Moves a piece between squares without enforcing chess rules; callers must validate beforehand.
     *
     * @param move desired movement
     * @return any captured piece so callers can restore state if needed
     */
    public Piece applyMove(Move move) {
        Objects.requireNonNull(move, "move");
        Piece moving = getPiece(move.from());
        Piece captured = getPiece(move.to());
        setPiece(move.to(), moving);
        setPiece(move.from(), null);
        return captured;
    }

    /**
     * Evaluates whether every square between the origin and destination is empty for sliding pieces.
     * The origin square is excluded while the destination square is checked separately by callers.
     *
     * @param from start coordinate
     * @param to   end coordinate
     * @return {@code true} when no blocking pieces exist along the path
     */
    public boolean isPathClear(Position from, Position to) {
        int fileStep = Integer.compare(to.file(), from.file());
        int rankStep = Integer.compare(to.rank(), from.rank());

        int currentFile = from.file() + fileStep;
        int currentRank = from.rank() + rankStep;

        while (currentFile != to.file() || currentRank != to.rank()) {
            if (squares[currentRank][currentFile] != null) {
                return false;
            }
            currentFile += fileStep;
            currentRank += rankStep;
        }
        return true;
    }

    /**
     * Produces a deep copy of the board so callers can experiment without mutating the live state.
     *
     * @return cloned {@link Board}
     */
    public Board copy() {
        Board clone = new Board();
        for (int rank = 0; rank < 8; rank++) {
            clone.squares[rank] = Arrays.copyOf(this.squares[rank], 8);
        }
        return clone;
    }

    /**
     * Renders the board as ASCII art, showing ranks top-down and algebraic files along the bottom.
     *
     * @return string representation suitable for console output
     */
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            sb.append(rank + 1).append(" ");
            for (int file = 0; file < 8; file++) {
                Piece piece = squares[rank][file];
                sb.append(piece == null ? '.' : piece.symbol()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h\n");
        return sb.toString();
    }
}
