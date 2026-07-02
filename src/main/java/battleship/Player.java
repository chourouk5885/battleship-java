package battleship;

public abstract class Player {
    protected final String name;
    protected final Board ownBoard = new Board();
    protected final CellState[][] trackingGrid = new CellState[Board.SIZE][Board.SIZE];

    protected Player(String name) {
        this.name = name;
        for (CellState[] row : trackingGrid) {
            java.util.Arrays.fill(row, CellState.EMPTY); // EMPTY == "unknown" on the tracking grid
        }
    }

    public String getName() { return name; }
    public Board getOwnBoard() { return ownBoard; }

    /** Chooses the next coordinate to fire at against the opponent. */
    public abstract Coordinate chooseAttack();

    /** Called after an attack this player made was resolved, so AI players can learn from it. */
    public void recordAttackResult(Coordinate c, AttackResult result) {
        if (result == AttackResult.HIT || result == AttackResult.SUNK) {
            trackingGrid[c.row][c.col] = CellState.HIT;
        } else if (result == AttackResult.MISS) {
            trackingGrid[c.row][c.col] = CellState.MISS;
        }
    }

    public boolean alreadyTargeted(Coordinate c) {
        CellState s = trackingGrid[c.row][c.col];
        return s == CellState.HIT || s == CellState.MISS;
    }

    public String renderTrackingGrid() {
        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 1; c <= Board.SIZE; c++) sb.append(String.format("%-3d", c));
        sb.append("\n");
        for (int r = 0; r < Board.SIZE; r++) {
            sb.append((char) ('A' + r)).append("  ");
            for (int c = 0; c < Board.SIZE; c++) {
                CellState s = trackingGrid[r][c];
                String symbol = s == CellState.HIT ? "X" : s == CellState.MISS ? "o" : ".";
                sb.append(String.format("%-3s", symbol));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
