package chess;

import java.util.Objects;

/**
 * Immutable coordinate on an 8x8 chess board using zero-based indexing internally.
 * Files run left-to-right (0 = a, 7 = h) and ranks bottom-to-top (0 = 1, 7 = 8).
 */
public record Position(int file, int rank) {

    /**
     * Validates the coordinate upon creation to ensure we never operate outside the board.
     *
     * @throws IllegalArgumentException when the file or rank falls outside 0-7
     */
    public Position {
        if (file < 0 || file > 7 || rank < 0 || rank > 7) {
            throw new IllegalArgumentException("Position must be within 0-7 for file and rank");
        }
    }

    /**
     * Converts algebraic notation (e.g., "e2") into a {@link Position}.
     *
     * @param notation the algebraic cell reference
     * @return parsed {@link Position}
     * @throws IllegalArgumentException when the text is malformed or outside the board
     */
    public static Position fromAlgebraic(String notation) {
        Objects.requireNonNull(notation, "notation");
        if (notation.length() != 2) {
            throw new IllegalArgumentException("Notation must be two characters like e2");
        }
        char fileChar = Character.toLowerCase(notation.charAt(0));
        char rankChar = notation.charAt(1);

        if (fileChar < 'a' || fileChar > 'h' || rankChar < '1' || rankChar > '8') {
            throw new IllegalArgumentException("Notation must be within a1 to h8");
        }

        int file = fileChar - 'a';
        int rank = rankChar - '1';
        return new Position(file, rank);
    }

    /**
     * Converts the internal zero-based coordinate to human-friendly algebraic notation.
     *
     * @return two-character algebraic coordinate such as "e4"
     */
    public String toAlgebraic() {
        return "%c%d".formatted('a' + file, rank + 1);
    }
}
