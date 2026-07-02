package battleship;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * A computer opponent using the classic two-mode Battleship strategy:
 *  - HUNT mode: fire at random, but only at cells where (row+col) is even.
 *    Every ship is at least 2 cells long, so it must occupy at least one
 *    "even" cell — this halves the average number of hunting shots needed
 *    compared to firing at every cell.
 *  - TARGET mode: once a hit lands, queue up its orthogonal neighbors and
 *    work through them until the ship is sunk, then return to hunting.
 */
public class ComputerPlayer extends Player {
    private final Random rng;
    private final Deque<Coordinate> targetQueue = new ArrayDeque<>();

    public ComputerPlayer(String name, Random rng) {
        super(name);
        this.rng = rng;
    }

    @Override
    public Coordinate chooseAttack() {
        while (!targetQueue.isEmpty()) {
            Coordinate c = targetQueue.poll();
            if (c.inBounds(Board.SIZE) && !alreadyTargeted(c)) {
                return c;
            }
        }
        return huntParityCell();
    }

    private Coordinate huntParityCell() {
        List<Coordinate> parityCandidates = new ArrayList<>();
        List<Coordinate> anyCandidates = new ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                if (alreadyTargeted(coord)) continue;
                anyCandidates.add(coord);
                if ((r + c) % 2 == 0) parityCandidates.add(coord);
            }
        }
        List<Coordinate> pool = parityCandidates.isEmpty() ? anyCandidates : parityCandidates;
        return pool.get(rng.nextInt(pool.size()));
    }

    @Override
    public void recordAttackResult(Coordinate c, AttackResult result) {
        super.recordAttackResult(c, result);
        if (result == AttackResult.HIT) {
            queueNeighbors(c);
        } else if (result == AttackResult.SUNK) {
            targetQueue.clear(); // that cluster is resolved, go back to hunting
        }
    }

    private void queueNeighbors(Coordinate c) {
        List<Coordinate> neighbors = new ArrayList<>();
        Collections.addAll(neighbors, c.up(), c.down(), c.left(), c.right());
        for (Coordinate n : neighbors) {
            if (n.inBounds(Board.SIZE) && !alreadyTargeted(n)) {
                targetQueue.addLast(n);
            }
        }
    }
}
