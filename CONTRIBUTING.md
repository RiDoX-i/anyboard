# Contributing to anyboard

Thanks for your interest in anyboard!

## Report a bug

Open an issue with:

- the game you played and whether you used the window or the terminal
- what you expected, and what happened instead
- your operating system and the output of `java -version`

If the computer made a bad move, include the position. The terminal prints it.

## Change the code

You need JDK 17 or newer and Maven.

1. Fork the repository and create a branch.
2. Make your change and add a test for it.
3. Run `mvn package`.
4. Open a pull request that explains what you changed and why.

For a big change, open an issue first so we can discuss it.

## Add an example game

A new example is most useful if it shows a kind of rule the others do not have. It needs:

- its own package in `examples`, with the game, a view and an evaluator if it uses `AlphaBetaPlayer`
- a test for each special rule
- a line in `GameCheckerTest`, so that its rules are checked
- an entry in `Main` and in the table in the README

## Change a computer player

Show that it helps. Let the old and the new version compete in `Arena` in at least two games, and put the result in the pull request.

## Keep it simple to adapt

People copy this code to make their own game, so a few things stay the way they are:

- `game` does not depend on other packages, and `ai` only depends on `game`.
- There are no dependencies apart from JUnit for the tests.
- A new method in `Game` has a default, so that existing games keep working.
