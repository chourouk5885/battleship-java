package battleship;

import java.util.Random;
import java.util.Scanner;

public class BattleshipGame {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Game game = new Game(scanner, new Random());
            game.play();
        }
    }
}
