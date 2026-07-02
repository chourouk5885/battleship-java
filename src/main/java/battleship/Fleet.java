package battleship;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Fleet {

    /** The standard Battleship fleet: name -> size. */
    public static Map<String, Integer> standardFleet() {
        Map<String, Integer> fleet = new LinkedHashMap<>();
        fleet.put("Carrier", 5);
        fleet.put("Battleship", 4);
        fleet.put("Cruiser", 3);
        fleet.put("Submarine", 3);
        fleet.put("Destroyer", 2);
        return fleet;
    }

    /** Randomly places the whole standard fleet on `board`, retrying placements that collide. */
    public static void placeRandomly(Board board, Random rng) {
        for (Map.Entry<String, Integer> entry : standardFleet().entrySet()) {
            boolean placed = false;
            while (!placed) {
                int row = rng.nextInt(Board.SIZE);
                int col = rng.nextInt(Board.SIZE);
                Orientation orientation = rng.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                placed = board.placeShip(entry.getKey(), entry.getValue(), new Coordinate(row, col), orientation);
            }
        }
    }

    /** Interactively places the whole standard fleet on `board` via console prompts. */
    public static void placeInteractively(Board board, Scanner scanner) {
        for (Map.Entry<String, Integer> entry : standardFleet().entrySet()) {
            String name = entry.getKey();
            int size = entry.getValue();
            boolean placed = false;
            while (!placed) {
                System.out.println(board.render(true));
                System.out.printf("Place your %s (size %d). Enter start coordinate and orientation (H/V), e.g. \"B5 H\": ", name, size);
                String line = scanner.nextLine().trim();
                String[] parts = line.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Please enter a coordinate and H or V, e.g. \"B5 H\".");
                    continue;
                }
                Coordinate start;
                try {
                    start = Coordinate.parse(parts[0]);
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                    continue;
                }
                Orientation orientation;
                if (parts[1].equalsIgnoreCase("H")) orientation = Orientation.HORIZONTAL;
                else if (parts[1].equalsIgnoreCase("V")) orientation = Orientation.VERTICAL;
                else {
                    System.out.println("Orientation must be H or V.");
                    continue;
                }
                placed = board.placeShip(name, size, start, orientation);
                if (!placed) {
                    System.out.println("That doesn't fit there (off the board or overlaps another ship). Try again.");
                }
            }
        }
    }
}
