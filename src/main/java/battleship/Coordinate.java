package battleship;

import java.util.Objects;

/** An immutable (row, col) position on the board, 0-indexed internally. */
public final class Coordinate {
    public final int row;
    public final int col;

    public Coordinate(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Parses classic notation like "B5" (row letter + 1-indexed column). */
    public static Coordinate parse(String input) {
        if (input == null || input.length() < 2) {
            throw new IllegalArgumentException("Enter a coordinate like B5.");
        }
        char rowChar = Character.toUpperCase(input.charAt(0));
        int row = rowChar - 'A';
        int col;
        try {
            col = Integer.parseInt(input.substring(1).trim()) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a coordinate like B5.");
        }
        return new Coordinate(row, col);
    }

    public boolean inBounds(int size) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    /** Returns the four orthogonal neighbors, without bounds checking. */
    public Coordinate up()    { return new Coordinate(row - 1, col); }
    public Coordinate down()  { return new Coordinate(row + 1, col); }
    public Coordinate left()  { return new Coordinate(row, col - 1); }
    public Coordinate right() { return new Coordinate(row, col + 1); }

    @Override
    public String toString() {
        return "" + (char) ('A' + row) + (col + 1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate c = (Coordinate) o;
        return row == c.row && col == c.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
