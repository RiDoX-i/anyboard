# anyboard

An empty board game in Java that you turn into your own. You write the rules in one class, and anyboard gives you the rest: a computer opponent, a window, undo, and a checker that finds mistakes in your rules.

<p>
  <img src="docs/othello.png" alt="Othello in the anyboard window" height="300">
  <img src="docs/connectfour.png" alt="Connect Four in the anyboard window" height="300">
</p>
<p>
  <img src="docs/kalah.png" alt="Kalah in the anyboard window" width="420">
</p>

It comes with Tic-tac-toe, Connect Four, Othello, Kalah and the dice game Pig, so there is a working example for most kinds of rules. It needs Java and nothing else: no other libraries.

**Contents:** [Try it](#try-it) · [Does my game fit?](#does-my-game-fit) · [Make it your game](#make-it-your-game) · [Recipes](#recipes) · [The computer player](#the-computer-player) · [When something is wrong](#when-something-is-wrong) · [How the code is organised](#how-the-code-is-organised)

## Try it

You need JDK 17 or newer, Maven and Git. Clone this repository, open its folder in a terminal and run:

```
mvn package
java -jar target/anyboard.jar othello
```

Replace `othello` with `tictactoe`, `connectfour`, `kalah`, `pig` or `mygame`. Add `--console` to play in the terminal instead of a window.

`mygame` is the empty game. It already runs: two players fill a board, and nobody wins. That is where you start.

## Does my game fit?

| Your game has | Supported | Look at |
|---|---|---|
| Pieces that are put on a board | Yes | [TicTacToe](src/main/java/com/anyboard/examples/tictactoe/TicTacToe.java) |
| Pieces that move and capture | Yes | [Recipe](#pieces-that-move) |
| Moves that change other pieces | Yes | [Othello](src/main/java/com/anyboard/examples/othello/Othello.java) |
| Passing | Yes | [Othello](src/main/java/com/anyboard/examples/othello/Othello.java) |
| Extra turns | Yes | [Kalah](src/main/java/com/anyboard/examples/kalah/Kalah.java) |
| No grid, or no board at all | Yes | [Kalah](src/main/java/com/anyboard/examples/kalah/Kalah.java), [Pig](src/main/java/com/anyboard/examples/pig/Pig.java) |
| Dice or shuffled cards | Yes, with `MonteCarloPlayer` | [Pig](src/main/java/com/anyboard/examples/pig/Pig.java) |
| Three or more players | Yes, with `MonteCarloPlayer` | [Pig](src/main/java/com/anyboard/examples/pig/Pig.java) |
| Hidden cards | Yes, with `MonteCarloPlayer` | [Recipe](#hidden-cards) |
| Everybody choosing at the same time | With a trick: ask one after the other and [hide](#hidden-cards) the first choices | |
| Real time, or endless choices such as the angle of a shot | No | |

## Make it your game

The empty game is in [MyGame.java](src/main/java/com/anyboard/mygame/MyGame.java), with a comment at each step below. As an example, we turn it into **Gomoku**: whoever gets five in a row wins.

Two words come back all the time:

- A **state** is everything you need to continue a match: the board, whose turn it is, and whatever else your rules must remember.
- A **move** is one choice of a player. Here it is the cell to put a piece on.

A state never changes. A move makes a *new* state, so undo works by itself and the computer can try things without touching your match.

### Step 1: the pieces

`Piece` lists what can be on the board. Gomoku has one kind for each player, so it stays as it is. For chess you would write something like `record Piece(Color color, Kind kind)`.

### Step 2: the state

Gomoku must remember who won. Add a `winner`, which is `null` until somebody has five in a row:

```java
public record State(Board<Piece> board, Piece turn, Piece winner) {
```

Keep it a record, and do not put arrays in it. `Board` and `List` are fine.

### Step 3: the beginning

The board starts empty and nobody has won:

```java
return new State(board, Piece.DARK, null);
```

To put pieces on the board first, use `board.with(new Cell(0, 0), Piece.DARK)`. Row 0 is at the top and column 0 is on the left.

### Step 4: the legal moves

Every empty cell, until somebody wins. **An empty list means the match is over**, so there is no separate method for that:

```java
public List<Cell> legalMoves(State state) {
    if (state.winner() != null) {
        return List.of();
    }
    return state.board().emptyCells();
}
```

### Step 5: what a move changes

Put the piece down, see if it completes a line, and give the turn to the other player. Import `com.anyboard.game.Direction` for this one:

```java
public State play(State state, Cell move) {
    Board<Piece> board = state.board().with(move, state.turn());
    Piece winner = null;
    for (Direction direction : Direction.LINES) {
        if (board.lineLength(move, direction) >= 5) {
            winner = state.turn();
        }
    }
    return new State(board, state.turn().other(), winner);
}
```

You do not have to check whether the move is legal. That has already happened.

### Step 6: who won

1 for a win, 0 for a loss, 0.5 for a draw:

```java
public double result(State state, int player) {
    if (state.winner() == null) {
        return 0.5;
    }
    return state.winner().ordinal() == player ? 1 : 0;
}
```

Players are numbered from 0. `ordinal()` gives 0 for the first piece in the list and 1 for the second.

**Your game is finished.** Run it:

```
mvn package
java -jar target/anyboard.jar mygame
```

`mvn package` also plays random matches with your rules and stops with an explanation if something is wrong. Then you can play against a computer that already understands Gomoku, because it needs nothing but the rules.

### Step 7: how it looks

[MyGameView.java](src/main/java/com/anyboard/mygame/MyGameView.java) tells the window four things:

| Method | What it answers |
|---|---|
| `rows`, `columns` | How big the board is |
| `tokenAt` | What to draw on a cell: `Token.disc(color)`, `Token.text("♞")`, or `null` for nothing |
| `clicks` | Which cells to click for a move: one to put a piece down, two to move it |
| `playerName`, `cellColor` | Names and colours, if you do not like the defaults |

The window finds out by itself what can be clicked, and shows it.

### Step 8: a better opponent

Optional. `MonteCarloPlayer` learns everything from the rules. If you know what a good position looks like, you can tell `AlphaBetaPlayer` in an evaluator. Create `MyGameEvaluator.java` next to your game:

```java
package com.anyboard.mygame;

import com.anyboard.ai.Evaluator;
import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;
import com.anyboard.mygame.MyGame.Piece;

/** Looks at every five cells in a line. The fuller they are, the better. */
public final class MyGameEvaluator implements Evaluator<MyGame.State> {

    @Override
    public double evaluate(MyGame.State state, int player) {
        Piece mine = Piece.values()[player];
        double score = 0;
        for (Cell start : state.board().cells()) {
            for (Direction direction : Direction.LINES) {
                score += valueOfFive(state.board(), start, direction, mine);
            }
        }
        return score;
    }

    private static double valueOfFive(
            Board<Piece> board, Cell start, Direction direction, Piece mine) {
        int my = 0;
        int their = 0;
        Cell cell = start;
        for (int i = 0; i < 5; i++) {
            if (!board.contains(cell)) {
                return 0;
            }
            if (board.has(cell, mine)) {
                my++;
            } else if (!board.isEmpty(cell)) {
                their++;
            }
            cell = cell.step(direction);
        }
        // With pieces of both players in it, nobody can complete this line any more.
        return my > 0 && their > 0 ? 0 : Math.pow(10, my) - Math.pow(10, their);
    }
}
```

Then let the two compete before you decide:

```java
Player<MyGame.State, Cell> mine =
        new AlphaBetaPlayer<>(new MyGameEvaluator(), Duration.ofMillis(200));
Player<MyGame.State, Cell> other = new MonteCarloPlayer<>(Duration.ofMillis(200));

double[] points = Arena.play(new MyGame(), List.of(mine, other), 40);
```

With 0.2 seconds for each move, this evaluator gets 37.5 points out of 40. Measuring matters: a first version only looked for the longest line, also when the opponent had already blocked it, and got 11.5.

To use your player in the game, change the `mygame` lines in [Main.java](src/main/java/com/anyboard/Main.java).

## Recipes

### Pieces that move

Make a move of two cells:

```java
public record Move(Cell from, Cell to) {}
```

Follow each direction until something is in the way. This is a rook. Use `Direction.DIAGONAL` for a bishop, `Direction.ALL` for a queen, and `from.step(2, 1)` and so on for a knight:

```java
for (Cell from : state.board().cellsWith(state.turn())) {
    for (Direction direction : Direction.STRAIGHT) {
        Cell to = from.step(direction);
        while (state.board().isEmpty(to)) {
            moves.add(new Move(from, to));
            to = to.step(direction);
        }
        if (state.board().has(to, state.turn().other())) {
            moves.add(new Move(from, to));
        }
    }
}
```

`isEmpty` and `has` answer no outside the board, so you do not have to check the edges. In `play`, `state.board().move(move.from(), move.to())` moves the piece and captures what was there. In the view, `clicks` returns `List.of(move.from(), move.to())`.

### A choice on arrival

A pawn can become a queen or a knight with the same two clicks. Add the choice to the move, as in `record Move(Cell from, Cell to, Kind becomes)`, and return both from `legalMoves`. The window sees that the clicks are the same and asks. It shows the `toString` of each move.

### Passing and extra turns

`playerToMove` decides who is next, so return whoever your rules say. [Othello](src/main/java/com/anyboard/examples/othello/Othello.java) skips a player who cannot move, and [Kalah](src/main/java/com/anyboard/examples/kalah/Kalah.java) gives an extra turn. For several jumps in a row, as in checkers, keep the same player and remember in the state which piece has to go on.

### Moves that are forbidden because of what happens next

You may not leave your king in check. Try each move with `play`, look at the result, and leave the bad ones out of `legalMoves`.

### Games that could go on forever

Count in the state, and return no more moves when the count is too high. For example, count the moves since the last capture and call it a draw at 100.

### Dice

Luck is a player of its own. When it is time to roll, return `CHANCE` from `playerToMove` and every side of the die from `legalMoves`. One of them is drawn for you. If they are not all equally likely, say so in `probability`. See [Pig](src/main/java/com/anyboard/examples/pig/Pig.java).

### Three or more players

Override `players`. In a draw the winners share the point: two winners get 0.5 each.

### Hidden cards

The state holds all the cards, also the ones a player cannot see. Override `guessHidden` so that the computer does not peek: it returns the same state with those cards shuffled and dealt again. [HiddenCardTest](src/test/java/com/anyboard/ai/HiddenCardTest.java) has a tiny example. Use only `MonteCarloPlayer` for such games, because `AlphaBetaPlayer` would look at every card. Your view decides what people see, so draw the back of a card where needed.

### Hexagons, rings and other boards

The state can be anything. Use `List`, `Map` or your own record instead of `Board`, and number the places yourself, like [Kalah](src/main/java/com/anyboard/examples/kalah/Kalah.java) does. [KalahView](src/main/java/com/anyboard/examples/kalah/KalahView.java) shows how to put such a board in the window, and the terminal works with every game.

## The computer player

| | `AlphaBetaPlayer` | `MonteCarloPlayer` |
|---|---|---|
| How it thinks | Looks ahead and expects the best answer to every move | Plays thousands of random matches and sees what works |
| Players | 2 | Any number |
| Dice and hidden cards | No | Yes |
| Needs | An `Evaluator` for all but small games | Only the rules |
| Choose it when | You can say what a good position looks like | You cannot, or your game has luck |

Both get a time limit for each move. More time makes them stronger.

```java
new AlphaBetaPlayer<>(new OthelloEvaluator(), Duration.ofSeconds(1));
new MonteCarloPlayer<>(Duration.ofSeconds(1));
```

To make the computer **easier to beat**, limit how far it looks with a third argument: `new AlphaBetaPlayer<>(evaluator, time, 2)` looks two moves ahead.

### How strong is it?

Points out of 40 matches with 0.1 seconds for each move, where a draw is half a point. In the last column the matches start from different random openings, and each opening is played twice with the sides swapped:

| Game | Alpha-beta against random moves | Monte Carlo against random moves | Alpha-beta against Monte Carlo |
|---|---|---|---|
| Tic-tac-toe | 37 | 38.5 | 20 (all draws) |
| Connect Four | 40 | 40 | 26.5 |
| Othello | 40 | 40 | 40 |
| Kalah | 40 | 40 | 33 |

### Is it unbeatable?

In Tic-tac-toe, yes. [A test](src/test/java/com/anyboard/ai/AlphaBetaPlayerTest.java) plays every possible opponent against it, and it never loses.

In bigger games `AlphaBetaPlayer` is perfect from the moment it can see the end of every line, which usually happens in the last part of a match. Before that it is as good as its time and its evaluator. No program can promise more for every game.

### Tips for a good evaluator

- Start with one idea, such as counting pieces, and measure each change in the `Arena`.
- What is good for one player must be equally bad for the other.
- Keep it fast. Looking one move further usually helps more than a clever detail.
- Do not score wins and losses. The computer finds those by itself.

## When something is wrong

`GameChecker` plays random matches with your rules and explains what it finds. [MyGameTest](src/test/java/com/anyboard/mygame/MyGameTest.java) calls it each time you run `mvn package`.

| What you see | What to do |
|---|---|
| `play changed the state it was given` | Copy before you change. Write `new ArrayList<>(state.cards())`, not `state.cards().add(...)`. |
| `gave two different states` or `Moves need equals` | Use records, enums and lists. An array inside a record is never equal to another one. |
| `The match did not end` | [Add a rule](#games-that-could-go-on-forever) that stops it. |
| `The results of all players add up to 2.0` | Only one player can win. In a draw everybody shares the point. |
| `AlphaBetaPlayer only plays games without luck` | Use `MonteCarloPlayer`. |
| The computer plays badly | Look at your evaluator first. Then give it more time, or let it compete with the other player. |
| `UnsupportedClassVersionError` | Your `java` is older than 17. Check with `java -version`. |

## How the code is organised

| Package | What it contains |
|---|---|
| [`game`](src/main/java/com/anyboard/game) | `Game` is the interface you implement. `Board`, `Cell` and `Direction` help with grids, `Match` keeps the history, and `GameChecker` tests your rules. |
| [`ai`](src/main/java/com/anyboard/ai) | The computer players, `Evaluator` and `Arena` |
| [`ui`](src/main/java/com/anyboard/ui) | The window and the terminal |
| [`mygame`](src/main/java/com/anyboard/mygame) | The empty game |
| [`examples`](src/main/java/com/anyboard/examples) | Five finished games |

`game` knows nothing about the other packages, and `ai` only knows `game`. You can use the rules and the computer player without the window, for example on a server.

To use anyboard from another Maven project, run `mvn install` here and add this there:

```xml
<dependency>
  <groupId>com.anyboard</groupId>
  <artifactId>anyboard</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

## Where it comes from

anyboard started as an Othello game written in Processing, where the rules, the turns and the drawing were mixed together. It was taken apart and rebuilt so that each part works for any game.

## Contributing

Bug reports, new example games and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE). You can use anyboard in your own games, including ones you sell.
