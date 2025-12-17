package chess;

/**
 * The king moves exactly one square in any direction and cannot leap over pieces.
 * Castling is omitted for simplicity in this educational implementation.
 */
public record King(Color color) implements Piece {

    /**
     * Reports the human-friendly name for the piece, helpful for logs and prompts.
     */
    @Override
    public String type() {
        return "KING";
    }

    /**
     * Determines whether the king can step to the target square based solely on movement rules.
     *
     * @param move  requested move coordinates
     * @param board current board state
     * @return {@code true} when the destination is at most one square away in any direction
     */
    @Override
    public boolean canMove(Move move, Board board) {
        int fileDiff = Math.abs(move.to().file() - move.from().file());
        int rankDiff = Math.abs(move.to().rank() - move.from().rank());
        return fileDiff <= 1 && rankDiff <= 1;
    }

    /**
     * Supplies a Unicode-friendly symbol; uppercase for White, lowercase for Black for clarity.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'K' : 'k';
    }
}
