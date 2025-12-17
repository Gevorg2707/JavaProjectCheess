package chess;

/**
 * Core contract all chess pieces implement so the board and rules can remain generic.
 */
public sealed interface Piece permits King, Queen, Rook, Bishop, Knight, Pawn {

    /**
     * Reports the color owning the piece, which is vital for turn control and captures.
     *
     * @return {@link Color} owning the piece
     */
    Color color();

    /**
     * Describes the type in a user-friendly, uppercase name.
     *
     * @return string label such as "KING"
     */
    String type();

    /**
     * Indicates whether a move obeys the raw movement rules for the piece, ignoring check state.
     * Implementations may query the {@link Board} for occupancy and available lanes.
     *
     * @param move  desired move coordinates
     * @param board current board state
     * @return {@code true} when the piece can legally reach the destination
     */
    boolean canMove(Move move, Board board);

    /**
     * Supplies the single-character symbol used to render the board (uppercase for White, lowercase for Black).
     *
     * @return printable symbol
     */
    char symbol();
}
