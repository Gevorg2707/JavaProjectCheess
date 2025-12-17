package chess;

/**
 * The knight travels in an L-shape (two squares along one axis then one perpendicular) and can leap over pieces.
 */
public record Knight(Color color) implements Piece {

    /**
     * Reports the piece type in uppercase for readability.
     */
    @Override
    public String type() {
        return "KNIGHT";
    }

    /**
     * Confirms the L-shaped motion while ignoring intervening pieces because knights can jump.
     *
     * @param move  planned move
     * @param board board context (unused but part of the interface)
     * @return {@code true} when the move is a 2x1 or 1x2 displacement
     */
    @Override
    public boolean canMove(Move move, Board board) {
        int fileDiff = Math.abs(move.to().file() - move.from().file());
        int rankDiff = Math.abs(move.to().rank() - move.from().rank());
        return (fileDiff == 2 && rankDiff == 1) || (fileDiff == 1 && rankDiff == 2);
    }

    /**
     * Chooses the conventional chess letter to represent the knight.
     */
    @Override
    public char symbol() {
        return color() == Color.WHITE ? 'N' : 'n';
    }
}
