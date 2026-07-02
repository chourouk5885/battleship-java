package battleship;

import java.util.Scanner;

public class HumanPlayer extends Player {
    private final Scanner scanner;

    public HumanPlayer(String name, Scanner scanner) {
        super(name);
        this.scanner = scanner;
    }

    @Override
    public Coordinate chooseAttack() {
        while (true) {
            System.out.print("Fire at (e.g. B5): ");
            String input = scanner.nextLine();
            Coordinate c;
            try {
                c = Coordinate.parse(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }
            if (!c.inBounds(Board.SIZE)) {
                System.out.println("That's off the board. Try again.");
                continue;
            }
            if (alreadyTargeted(c)) {
                System.out.println("You already fired there. Try again.");
                continue;
            }
            return c;
        }
    }
}
