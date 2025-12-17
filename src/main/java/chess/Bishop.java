package chess;

/**
 * The bishop slides diagonally across any number of empty squares.
 */
public record Bishop(Color color) implements Piece {

    /**
     * Declares the piece type for descriptive output.
     */
    @Override
    public String type() {
        return "BISHOP";
    }

    /**
     * Validates that the bishop travels on a diagonal and that no pieces obstruct its route.
     *
     * @param move  intended move
     * @param board active board state
     * @return {@code true} when the move stays on a diagonal and the path is clear
     */
    @Override
    public boolean canMove(Move move, Board board) {
        int fileDiff = Math.abs(move.to().file() - move.from().file());
        int rankDiff = Math.abs(move.to().rank() - move.from().rank());
        if (fileDiff != rankDiff) {
            return false;
        }
        return board.isPathClear(move.from(), move.to());
    }

    /**
     * Uses a concise symbol to align with common chess notation in diagrams.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'B' : 'b';
    }
}
