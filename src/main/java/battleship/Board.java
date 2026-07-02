package battleship;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int SIZE = 10;

    private final CellState[][] grid;
    private final List<Ship> ships = new ArrayList<>();

    public Board() {
        grid = new CellState[SIZE][SIZE];
        for (CellState[] row : grid) {
            java.util.Arrays.fill(row, CellState.EMPTY);
        }
    }

    /**
     * Attempts to place a ship starting at `start`, extending in `orientation`.
     * Returns true and commits the placement if every cell is in-bounds and empty;
     * otherwise leaves the board unchanged and returns false.
     */
    public boolean placeShip(String name, int size, Coordinate start, Orientation orientation) {
        List<Coordinate> cells = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int r = start.row + (orientation == Orientation.VERTICAL ? i : 0);
            int c = start.col + (orientation == Orientation.HORIZONTAL ? i : 0);
            Coordinate coord = new Coordinate(r, c);
            if (!coord.inBounds(SIZE) || grid[r][c] != CellState.EMPTY) {
                return false;
            }
            cells.add(coord);
        }
        Ship ship = new Ship(name, cells);
        for (Coordinate c : cells) {
            grid[c.row][c.col] = CellState.SHIP;
        }
        ships.add(ship);
        return true;
    }

    /** Resolves an attack against this board and updates its own grid accordingly. */
    public AttackResult receiveAttack(Coordinate c) {
        if (!c.inBounds(SIZE)) return AttackResult.OUT_OF_BOUNDS;

        CellState state = grid[c.row][c.col];
        if (state == CellState.HIT || state == CellState.MISS) {
            return AttackResult.ALREADY_ATTACKED;
        }
        if (state == CellState.SHIP) {
            grid[c.row][c.col] = CellState.HIT;
            for (Ship ship : ships) {
                if (ship.registerHit(c)) {
                    return ship.isSunk() ? AttackResult.SUNK : AttackResult.HIT;
                }
            }
            return AttackResult.HIT; // unreachable in practice
        }
        grid[c.row][c.col] = CellState.MISS;
        return AttackResult.MISS;
    }

    public boolean allShipsSunk() {
        for (Ship s : ships) if (!s.isSunk()) return false;
        return !ships.isEmpty();
    }

    public List<Ship> getShips() { return ships; }

    public CellState stateAt(Coordinate c) { return grid[c.row][c.col]; }

    /** Renders this board. If revealShips is false, SHIP cells are shown as water (fog of war). */
    public String render(boolean revealShips) {
        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 1; c <= SIZE; c++) sb.append(String.format("%-3d", c));
        sb.append("\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append((char) ('A' + r)).append("  ");
            for (int c = 0; c < SIZE; c++) {
                CellState s = grid[r][c];
                String symbol;
                switch (s) {
                    case HIT: symbol = "X"; break;
                    case MISS: symbol = "o"; break;
                    case SHIP: symbol = revealShips ? "#" : "."; break;
                    default: symbol = "."; break;
                }
                sb.append(String.format("%-3s", symbol));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
