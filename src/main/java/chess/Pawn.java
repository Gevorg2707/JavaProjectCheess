package chess;

/**
 * The pawn advances forward (toward the opponent) with optional diagonals for captures and a two-step opener.
 * En-passant and promotion are intentionally omitted to keep the sample compact.
 */
public record Pawn(Color color) implements Piece {

    /**
     * Describes the piece type for user-facing explanations.
     */
    @Override
    public String type() {
        return "PAWN";
    }

    /**
     * Validates forward moves and diagonal captures based on the pawn's orientation.
     *
     * @param move  proposed move
     * @param board current board layout
     * @return {@code true} when the pawn follows standard movement rules
     */
    @Override
    public boolean canMove(Move move, Board board) {
        int direction = color() == Color.WHITE ? 1 : -1;
        int fileDiff = move.to().file() - move.from().file();
        int rankDiff = move.to().rank() - move.from().rank();

        // Straight advances
        if (fileDiff == 0) {
            if (rankDiff == direction && board.isEmpty(move.to())) {
                return true;
            }
            int startingRank = color() == Color.WHITE ? 1 : 6;
            Position intermediate = new Position(move.from().file(), move.from().rank() + direction);
            if (move.from().rank() == startingRank && rankDiff == 2 * direction && board.isEmpty(intermediate) && board.isEmpty(move.to())) {
                return true;
            }
        }

        // Diagonal captures
        if (Math.abs(fileDiff) == 1 && rankDiff == direction && !board.isEmpty(move.to())) {
            Piece target = board.getPiece(move.to());
            return target != null && target.color() != color();
        }

        return false;
    }

    /**
     * Displays the pawn using lowercase or uppercase depending on color, matching typical chess diagrams.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'P' : 'p';
    }
}
