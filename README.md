# Battleship (Java)

A console Battleship game in Java — human vs. a computer opponent that
plays with a real hunt/target strategy, not random guessing. Pure Java
standard library, no external dependencies, no build tool required.

## Play
```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out battleship.BattleshipGame
```

## How to play
1. **Setup**: choose `r` to have your fleet placed randomly (fastest way to
   start), or `m` to place each of your 5 ships yourself.
   - Manual placement format: `B5 H` — a coordinate plus `H` or `V` for
     horizontal/vertical. This format is **only used during setup**.
2. **Taking turns**: once the game starts, you and the computer alternate
   firing. To fire, type **just the coordinate** — no letter afterward:
   ```
   Fire at (e.g. B5): B5
   ```
3. **Reading the boards**: each turn prints two grids —
   - *"Your fleet"* — your own ships (`#`) and where the computer has
     fired at you (`X` = hit, `o` = miss)
   - *"Your shots on the enemy"* — what you've learned about the enemy's
     board from your own shots (`X` = hit, `o` = miss; unmarked cells are
     still unknown)
4. The game ends automatically and announces a winner the moment one
   fleet is entirely sunk.

Rules in short: standard 10×10 board, 5 ships (Carrier 5, Battleship 4,
Cruiser 3, Submarine 3, Destroyer 2), each player takes one shot per turn,
first to sink the opponent's entire fleet wins.

## The AI opponent
The computer plays with the classic two-mode Battleship strategy:
- **Hunt mode**: fires at random, but only at cells where `(row + col)` is
  even. Every ship is at least 2 cells long, so it's guaranteed to occupy
  at least one such cell — this checkerboard-parity trick roughly halves
  the number of shots needed to find a ship compared to firing at every
  cell in order.
- **Target mode**: once a shot lands a hit, it queues up that cell's
  orthogonal neighbors and works through them until the ship sinks, then
  drops back into hunt mode.

This is a real, provably-faster search strategy, not a difficulty slider —
the `Tests.java` suite includes a full computer-vs-board simulation that
confirms it always sinks a fleet in fewer than 100 shots (a full 10×10
board has 100 cells).

## Project structure
```
src/main/java/battleship/
  Coordinate.java      — (row, col) position, parses "B5"-style input
  Orientation.java      — HORIZONTAL / VERTICAL
  CellState.java         — EMPTY / SHIP / HIT / MISS
  AttackResult.java      — HIT / SUNK / MISS / ALREADY_ATTACKED / OUT_OF_BOUNDS
  Ship.java               — tracks its own cells and hits, knows if it's sunk
  Board.java               — grid, ship placement, attack resolution, rendering
  Player.java (abstract)    — a player's board + what they know about the opponent
  HumanPlayer.java           — reads coordinates from the console
  ComputerPlayer.java         — hunt/target AI described above
  Fleet.java                   — standard 5-ship fleet, random & interactive placement
  Game.java                     — turn loop
  BattleshipGame.java            — entry point

src/test/java/battleship/
  Tests.java  — hand-rolled test suite (no JUnit needed): ship sinking,
                collision detection, out-of-bounds handling, coordinate
                parsing, random placement integrity, and two AI-behavior
                tests (targets neighbors after a hit; always wins within
                a bounded number of shots)
```

## Run the tests
```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp out -d out src/test/java/battleship/Tests.java
java -cp out battleship.Tests
```
All 16 checks should print `PASS`.

## Requirements
JDK 11 or later. No external libraries — that's also why the tests are
hand-rolled instead of using JUnit, to keep the project runnable with
nothing but `javac`/`java` on the PATH.

## Possible extensions
- Swing or JavaFX GUI instead of the console
- Difficulty levels for the AI (e.g. a "hard" mode using probability-density
  targeting instead of just parity hunting)
- Multiplayer over a socket
