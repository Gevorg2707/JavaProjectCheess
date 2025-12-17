package chess;

/**
 * Represents the two player colors used throughout the chess engine.
 */
public enum Color {
    WHITE,
    BLACK;

    /**
     * Provides the opposite color, which is handy for toggling the active side.
     *
     * @return the other {@link Color}
     */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
