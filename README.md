# Java Chess Tutor (Java 25)

Console-based chess application written for Java 25 that emphasizes readability and learning.
Every method is documented to explain the rules being enforced, making it a friendly reference
for newcomers to both Java and chess programming.

## Features
- Full 8x8 board with the standard starting position
- Rule enforcement for piece movement, check, checkmate, and stalemate
- Helpful commands for listing all legal moves or viewing help text
- Clear ASCII rendering of the board

## Running the app
1. Install JDK 25 or newer.
2. From the project root, compile the sources:
   ```bash
   javac -d out $(find src/main/java -name "*.java")
   ```
3. Launch the console game:
   ```bash
   java -cp out chess.Main
   ```

Use commands like `e2 e4` to move, `legal` to see your options, or `help` for more tips.
