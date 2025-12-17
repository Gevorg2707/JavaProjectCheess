package chess;

import java.util.Objects;

/**
 * Represents a single chess move with start and end coordinates.
 */
public record Move(Position from, Position to) {

    /**
     * Ensures neither coordinate is {@code null} and prevents silent issues later in the game flow.
     */
    public Move {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Parses user input in the form "e2 e4" into a {@link Move} instance.
     *
     * @param text raw move string, typically entered by a player
     * @return parsed {@link Move}
     * @throws IllegalArgumentException when the text cannot be split into two coordinates
     */
    public static Move parse(String text) {
        Objects.requireNonNull(text, "text");
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Enter moves as: <from> <to>, e.g., e2 e4");
        }
        return new Move(Position.fromAlgebraic(parts[0]), Position.fromAlgebraic(parts[1]));
    }
}
