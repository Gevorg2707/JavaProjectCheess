package chess;

/**
 * The queen combines rook and bishop movement: any number of squares along ranks, files, or diagonals.
 */
public record Queen(Color color) implements Piece {

    /**
     * Labels the piece type for user-facing messages.
     */
    @Override
    public String type() {
        return "QUEEN";
    }

    /**
     * Validates the queen's ability to slide horizontally, vertically, or diagonally without obstruction.
     *
     * @param move  requested move
     * @param board current board layout
     * @return {@code true} when the path aligns properly and remains clear
     */
    @Override
    public boolean canMove(Move move, Board board) {
        int fileDiff = Math.abs(move.to().file() - move.from().file());
        int rankDiff = Math.abs(move.to().rank() - move.from().rank());
        boolean straight = move.from().file() == move.to().file() || move.from().rank() == move.to().rank();
        boolean diagonal = fileDiff == rankDiff;
        if (!straight && !diagonal) {
            return false;
        }
        return board.isPathClear(move.from(), move.to());
    }

    /**
     * Uses uppercase for White and lowercase for Black to keep the board output easy to read.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'Q' : 'q';
    }
}
