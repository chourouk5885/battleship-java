package battleship;

import java.util.Random;
import java.util.Scanner;

public class Game {
    private final Scanner scanner;
    private final Random rng;
    private final HumanPlayer human;
    private final ComputerPlayer computer;

    public Game(Scanner scanner, Random rng) {
        this.scanner = scanner;
        this.rng = rng;
        this.human = new HumanPlayer("You", scanner);
        this.computer = new ComputerPlayer("Computer", rng);
    }

    public void play() {
        System.out.println("=== BATTLESHIP ===");
        setupFleets();

        System.out.println("\nFleets are placed. Let's begin.\n");
        boolean humansTurn = true;

        while (true) {
            if (humansTurn) {
                printBoards();
                Coordinate target = human.chooseAttack();
                AttackResult result = computer.getOwnBoard().receiveAttack(target);
                human.recordAttackResult(target, result);
                announce("You", target, result);
                if (computer.getOwnBoard().allShipsSunk()) {
                    printBoards();
                    System.out.println("\nAll enemy ships sunk. You win!");
                    return;
                }
            } else {
                Coordinate target = computer.chooseAttack();
                AttackResult result = human.getOwnBoard().receiveAttack(target);
                computer.recordAttackResult(target, result);
                announce("Computer", target, result);
                if (human.getOwnBoard().allShipsSunk()) {
                    printBoards();
                    System.out.println("\nYour fleet has been sunk. Computer wins.");
                    return;
                }
            }
            humansTurn = !humansTurn;
        }
    }

    private void setupFleets() {
        System.out.print("Place your fleet manually, or place it randomly? (m/r): ");
        String choice = scanner.nextLine().trim().toLowerCase();
        if (choice.startsWith("m")) {
            Fleet.placeInteractively(human.getOwnBoard(), scanner);
        } else {
            Fleet.placeRandomly(human.getOwnBoard(), rng);
            System.out.println("Your fleet was placed randomly.");
        }
        Fleet.placeRandomly(computer.getOwnBoard(), rng);
    }

    private void announce(String who, Coordinate c, AttackResult result) {
        switch (result) {
            case HIT:  System.out.println(who + " fired at " + c + " - HIT!"); break;
            case SUNK: System.out.println(who + " fired at " + c + " - HIT, ship SUNK!"); break;
            case MISS: System.out.println(who + " fired at " + c + " - miss."); break;
            default: break;
        }
    }

    private void printBoards() {
        System.out.println("\nYour fleet:");
        System.out.println(human.getOwnBoard().render(true));
        System.out.println("Your shots on the enemy:");
        System.out.println(human.renderTrackingGrid());
    }
}
