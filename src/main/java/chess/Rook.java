package chess;

/**
 * The rook slides horizontally or vertically across the board as long as no pieces block its path.
 */
public record Rook(Color color) implements Piece {

    /**
     * Identifies the piece type for status messages and logging.
     */
    @Override
    public String type() {
        return "ROOK";
    }

    /**
     * Confirms the rook moves in a straight line with an unobstructed corridor.
     *
     * @param move  requested movement
     * @param board current board state
     * @return {@code true} when either the file or rank matches and nothing blocks the way
     */
    @Override
    public boolean canMove(Move move, Board board) {
        boolean sameFile = move.from().file() == move.to().file();
        boolean sameRank = move.from().rank() == move.to().rank();
        if (!sameFile && !sameRank) {
            return false;
        }
        return board.isPathClear(move.from(), move.to());
    }

    /**
     * Supplies a user-friendly symbol matching conventional chess diagrams.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'R' : 'r';
    }
}
