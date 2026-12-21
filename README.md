# Slate Chess · Cheese-Game

**[Play Slate Chess online](https://slate-chess.ridafathima345.workers.dev/)** · [Java rules](Board.java) · [Tests](ChessTest.java)

Play against the computer or take turns with a friend on the same screen. The online game works without an account or Java installation. Games and scores stay in the current browser. There are no online rooms for players on different devices.

## How to play

1. Click **Play chess**. Choose your opponent, side and difficulty, then start a new game.
2. White moves first. Click a piece to see its legal destinations, then click a destination or drag the piece there.
3. Protect your king. If it is under attack, you are in **check**. If you cannot escape, it is **checkmate**. If you have no legal move and your king is safe, it is **stalemate**, a draw.

To castle, move the king two squares toward the rook. When a pawn reaches the opposite end, choose which piece it becomes. Use **Undo** to try a different move or flip the board to see the other player's perspective.

## How the code works

The game has one interface and two ways to calculate moves.

| File | Responsibility |
| --- | --- |
| [index.html](index.html) | HTML builds the screen, CSS styles it, and JavaScript handles input, animation, computer moves and browser storage. The public version calculates legal moves here. |
| [Board.java](Board.java) | Models the pieces and board. Checks which moves are legal in Java mode. |
| [Slate.java](Slate.java) | Runs a local Java web server. It loads the same interface in Java mode and answers requests to `/moves`. |
| [ChessTest.java](ChessTest.java) | Checks the rules without needing to open a browser. |

### Follow one move from click to board

Suppose White moves a pawn from **e2 to e4**. The Java board stores 64 squares in an array, starting with a8 at index 0. That puts e2 at 52 and e4 at 36.

1. The interface highlights moves for the selected pawn. In Java mode, the server has already sent the legal choices for this turn.
2. `candidate()` allows the two-square advance because the pawn is on its starting rank and both e3 and e4 are empty.
3. `legalMoves()` tries the move on a copy and checks whether White's king would be attacked. This catches moves that look valid but expose the king.
4. After the player chooses e4, the interface records the move, updates the board and asks for Black's legal replies.

This is the key check inside `Board.legalMoves()`:

```java
Board next = new Board(this, new Move(a, b, null));
if (next.threatened(next.king(white), white)) continue;
```

Here, `a` and `b` are the start and end squares. The last argument is empty because this trial move does not need a promotion choice. `continue` skips an unsafe move.

### Object-oriented design

- **Encapsulation** keeps the square array private inside `Board`. Other code can read a square with `at()` without getting the array itself.
- **Composition** means a board contains pieces. Each `Piece` has a color and a `Kind`.
- **Polymorphism** lets each `Kind` implement the same `attacks()` method differently. A knight checks for an L shape. A bishop checks for a diagonal. The board checks whether anything blocks the path.
- **Immutable records** keep a `Move` or `Piece` from changing after creation. A new board represents the next position, so trying a move leaves the original intact.

### How the computer plays

`bestMove()` compares legal choices. `negamax()` looks ahead and assumes the opponent will also try to find a strong move. Easy looks one turn ahead, Medium looks two and Hard looks three, counting each player's move as one turn. The easier levels add randomness so the computer is less predictable.

## Run locally

Using NetBeans? Create a Java application with JDK 17, put the three Java files and `index.html` in the source root, and run `Slate` as the main class. Keep the HTML file at the root of the runtime classpath.

For browser mode, open `index.html`. For Java mode, install a **JDK 17 or newer** and run these commands in the project folder:

```sh
javac -encoding UTF-8 -d build Board.java Slate.java ChessTest.java
java -cp build ChessTest
jar --create --file Slate.jar --main-class Slate -C build . index.html
java -jar Slate.jar
```

Open [the local game](http://127.0.0.1:18763/) if the browser does not open automatically. Keep the terminal open while playing. Press Ctrl+C to stop the server.

## How to check a change

The Java tests should print `Chess tests passed.` They count **197,281 legal move sequences** four half-moves deep from the starting position. They also check castling, en passant, promotion to a knight, checkmate and stalemate.

For a quick interface test, choose two players and play **f3, e5, g4, Qh4#**. Black should win by checkmate. Undo the last move and check that the game resumes.

The browser and Java versions have separate rule implementations. When changing a rule, test both modes. The public site is a Cloudflare Worker serving a copy of `index.html`. Publishing a new version requires redeploying that file after editing it on GitHub.
