package battleship;

import java.util.Random;

/** Lightweight test runner — no external test framework required. */
public class Tests {
    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        testShipSinking();
        testBoardPlacementCollision();
        testBoardOutOfBounds();
        testAlreadyAttacked();
        testCoordinateParsing();
        testFleetRandomPlacementNoOverlap();
        testComputerAIWinsEventually();
        testComputerAITargetsAfterHit();

        System.out.println("\n" + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    static void check(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS - " + label);
        } else {
            failed++;
            System.out.println("FAIL - " + label);
        }
    }

    static void testShipSinking() {
        Board board = new Board();
        board.placeShip("Destroyer", 2, new Coordinate(0, 0), Orientation.HORIZONTAL);
        AttackResult r1 = board.receiveAttack(new Coordinate(0, 0));
        check("first hit on a 2-cell ship returns HIT (not sunk yet)", r1 == AttackResult.HIT);
        AttackResult r2 = board.receiveAttack(new Coordinate(0, 1));
        check("second hit sinks the ship", r2 == AttackResult.SUNK);
        check("board reports all ships sunk", board.allShipsSunk());
    }

    static void testBoardPlacementCollision() {
        Board board = new Board();
        boolean first = board.placeShip("Destroyer", 2, new Coordinate(0, 0), Orientation.HORIZONTAL);
        boolean overlapping = board.placeShip("Submarine", 3, new Coordinate(0, 0), Orientation.VERTICAL);
        check("first placement succeeds", first);
        check("overlapping placement is rejected", !overlapping);
    }

    static void testBoardOutOfBounds() {
        Board board = new Board();
        boolean offBoard = board.placeShip("Carrier", 5, new Coordinate(0, 8), Orientation.HORIZONTAL);
        check("placement running off the edge is rejected", !offBoard);
        AttackResult r = board.receiveAttack(new Coordinate(-1, 0));
        check("attacking an out-of-bounds coordinate is reported", r == AttackResult.OUT_OF_BOUNDS);
    }

    static void testAlreadyAttacked() {
        Board board = new Board();
        board.placeShip("Destroyer", 2, new Coordinate(3, 3), Orientation.HORIZONTAL);
        board.receiveAttack(new Coordinate(3, 3));
        AttackResult repeat = board.receiveAttack(new Coordinate(3, 3));
        check("firing at the same cell twice is flagged ALREADY_ATTACKED", repeat == AttackResult.ALREADY_ATTACKED);
    }

    static void testCoordinateParsing() {
        Coordinate c = Coordinate.parse("C5");
        check("C5 parses to row 2, col 4", c.row == 2 && c.col == 4);
        check("coordinate round-trips through toString", c.toString().equals("C5"));

        boolean threw = false;
        try {
            Coordinate.parse("Z");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("malformed input throws instead of silently failing", threw);
    }

    static void testFleetRandomPlacementNoOverlap() {
        Random rng = new Random(42);
        Board board = new Board();
        Fleet.placeRandomly(board, rng);
        int totalCells = 0;
        for (Ship s : board.getShips()) totalCells += s.getSize();
        int expected = 5 + 4 + 3 + 3 + 2; // standard fleet
        check("random fleet placement occupies exactly the expected number of cells (no silent overlap loss)",
                totalCells == expected);
        check("random fleet placement created 5 ships", board.getShips().size() == 5);
    }

    /** Simulates a full computer-vs-computer game to confirm the AI can always finish a game. */
    static void testComputerAIWinsEventually() {
        Random rng = new Random(7);
        Board target = new Board();
        Fleet.placeRandomly(target, rng);

        ComputerPlayer attacker = new ComputerPlayer("AI", rng);
        int shots = 0;
        int maxShots = Board.SIZE * Board.SIZE + 10; // generous safety cap
        while (!target.allShipsSunk() && shots < maxShots) {
            Coordinate c = attacker.chooseAttack();
            AttackResult result = target.receiveAttack(c);
            attacker.recordAttackResult(c, result);
            shots++;
        }
        check("AI sinks the entire fleet within a bounded number of shots", target.allShipsSunk());
        check("AI needed fewer than a full board's worth of shots (parity hunting helps)", shots < Board.SIZE * Board.SIZE);
    }

    static void testComputerAITargetsAfterHit() {
        Random rng = new Random(1);
        Board board = new Board();
        board.placeShip("Destroyer", 2, new Coordinate(4, 4), Orientation.HORIZONTAL);

        ComputerPlayer ai = new ComputerPlayer("AI", rng);
        // force a hit, then verify the AI's very next shot is an orthogonal neighbor of that hit
        AttackResult result = board.receiveAttack(new Coordinate(4, 4));
        ai.recordAttackResult(new Coordinate(4, 4), result);
        Coordinate next = ai.chooseAttack();
        boolean isNeighbor = (next.row == 3 && next.col == 4) || (next.row == 5 && next.col == 4)
                || (next.row == 4 && next.col == 3) || (next.row == 4 && next.col == 5);
        check("after a hit, the AI's next shot targets an orthogonal neighbor", isNeighbor);
    }
}
