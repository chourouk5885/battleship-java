package battleship;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ship {
    private final String name;
    private final List<Coordinate> cells;
    private final Set<Coordinate> hits = new HashSet<>();

    public Ship(String name, List<Coordinate> cells) {
        this.name = name;
        this.cells = cells;
    }

    public String getName() { return name; }
    public int getSize() { return cells.size(); }
    public List<Coordinate> getCells() { return cells; }

    public boolean occupies(Coordinate c) {
        return cells.contains(c);
    }

    /** Records a hit at c. Returns true if c actually belongs to this ship. */
    public boolean registerHit(Coordinate c) {
        if (!occupies(c)) return false;
        hits.add(c);
        return true;
    }

    public boolean isSunk() {
        return hits.size() >= cells.size();
    }

    @Override
    public String toString() {
        return name + " (" + cells.size() + ")";
    }
}
