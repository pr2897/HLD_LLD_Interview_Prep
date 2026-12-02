import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

enum ObstacleType {
    SNAKE, LADDER
};

abstract class Obstacle {
    private String name;
    protected int src;
    protected int dest;

    public Obstacle(String name, int src, int dest) {
        this.name = name;
        this.src = src;
        this.dest = dest;

        if (!validate())
            throw new RuntimeException("Invalid src and destination");
    }

    public abstract boolean validate();

    public abstract String getType();

    public int getSrc() {
        return src;
    }

    public int getDest() {
        return dest;
    }

    public static class Factory {
        public static final Obstacle createObstacle(ObstacleType t, int start, int dest) {
            switch (t) {
                case SNAKE:
                    return new Snake(start, dest);
                case LADDER:
                    return new Ladder(start, dest);
                default:
                    throw new IllegalArgumentException("Unknown obstacle type: " + t);
            }
        }
    }
}

class Snake extends Obstacle {
    public Snake(int src, int desc) {
        super("Snake", src, desc);
    }

    @Override
    public boolean validate() {
        return src > dest;
    }

    @Override
    public String getType() {
        return String.format(" 🐍 ");
    }

}

class Ladder extends Obstacle {
    public Ladder(int src, int desc) {
        super("Ladder", src, desc);
    }

    @Override
    public boolean validate() {
        return src < dest;
    }

    @Override
    public String getType() {
        return String.format(" 🪜 ");
    }

}

interface GameStartStrategy {
    boolean isValid(Player p, int cnt);
}

abstract class GameOverStrategy {
    protected Board board;

    public GameOverStrategy(Board b) {
        this.board = b;
    }

    public abstract boolean isGameOver(Player p, int cnt);
}

class StartWithSpecialNumberStartegy implements GameStartStrategy {
    private int specialNumber;

    public StartWithSpecialNumberStartegy(int specialNumber) {
        this.specialNumber = specialNumber;
    }

    @Override
    public boolean isValid(Player p, int cnt) {
        if (!p.isFirstMoveMade() && cnt == specialNumber)
            return true;
        return false;
    }

}

class DefaultStartStrategy implements GameStartStrategy {
    @Override
    public boolean isValid(Player p, int count) {
        return true;
    }
}

class ExactGameEndStategy extends GameOverStrategy {
    public ExactGameEndStategy(Board b) {
        super(b);
    }

    @Override
    public boolean isGameOver(Player p, int d) {
        return board.getSize() == p.getPosition() + d;
    }
}

class Cell {
    private int id;
    private Obstacle obstacle;

    public Cell(int id) {
        this.id = id;
        obstacle = null;
    }

    public void setObstacle(Obstacle o) {
        this.obstacle = o;
    }

    public Obstacle getObstacle() {
        return obstacle;
    }
}

class Board {
    private final int size;
    private final Cell[] grid;
    private final Map<Integer, Integer> obstacleMap;

    public String getObstacle(int position) {
        return Objects.nonNull(grid[position].getObstacle()) ? grid[position].getObstacle().getType() : "";
    }

    public int move(int position) {
        return obstacleMap.getOrDefault(position, position);
    }

    public boolean containsObstacle(int position) {
        return obstacleMap.containsKey(position);
    }

    private Board(Builder b) {
        size = b.size;
        grid = Arrays.copyOf(b.grid, b.grid.length);
        obstacleMap = Collections.unmodifiableMap(b.obstacleMap);
    }

    public static class Builder {
        private int size;
        private Cell[] grid;
        private Map<Integer, Integer> obstacleMap;

        public Builder(int size) {
            this.size = size;
            obstacleMap = new HashMap<>();
            grid = new Cell[size+1];
            for (int i = 1; i <= size; i++)
                grid[i] = new Cell(i);
        }

        public Builder withObstacle(Obstacle o) {

            int src = o.getSrc();
            int dest = o.getDest();

            if (!(src > 0 && src <= size && dest > 0 && dest <= size))
                throw new RuntimeException("Invalid Board configuration...");

            grid[o.getSrc()].setObstacle(o);
            obstacleMap.put(o.getSrc(), o.getDest());
            return this;
        }

        public Board build() {
            return new Board(this);
        }
    }

    public int getSize() {
        return size;
    }
}

interface RollingStrategy {
    int roll();
}

class NormalDice implements RollingStrategy {
    @Override 
    public int roll() {
        return ThreadLocalRandom.current().nextInt(1, 7);
    }
}

class CrookedDice implements RollingStrategy {
    @Override
    public int roll() {
        int[] options = {2,4,6};
        return options[ThreadLocalRandom.current().nextInt(0,3)];
    }
}

class MultipleDice implements RollingStrategy {
    private int numberOfDice;
    public MultipleDice(int numberOfDice) {
        this.numberOfDice = numberOfDice;
    }
    @Override
    public int roll() {
        int total = 0;
        for(int i=0;i<numberOfDice;i++) {
            total += ThreadLocalRandom.current().nextInt(1,7);
        }
        return total;
    }
}

class Player {
    private int position;
    private String name;
    private boolean isFirstMoveMade;

    public Player(String name) {
        this.name = name;
        this.position = 0;
        isFirstMoveMade = false;
    }

    public int getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public boolean isFirstMoveMade() {
        return isFirstMoveMade;
    }

    public void move(int position) {
        this.position = position;
    }

    public void setFirstMoveMade() {
        this.isFirstMoveMade = true;
    }

}

class Game {
    private static AtomicInteger gameId = new AtomicInteger(0);

    private int id;
    private boolean isGameOver;
    private Player winner;
    private final ArrayDeque<Player> players;
    private final Board board;
    private final GameStartStrategy startStrategy;
    private final GameOverStrategy endStategy;
    private final RollingStrategy dice;

    private Game(Builder b) {
        winner = null;
        id = gameId.incrementAndGet();
        isGameOver = false;
        players = new ArrayDeque<>(b.players);
        board = b.board;
        startStrategy = b.startStrategy;
        endStategy = b.endStategy;
        dice = b.dice;
    }

    public String play() {
        if (isGameOver) {
            String res = "Game Over!! [ '" + winner.getName() + "' WON ]";
            System.out.println(res);
            return res;
        }

        StringBuffer b = new StringBuffer();
        Player p = players.poll();
        int cnt = dice.roll();
        b.append(String.format("[%s 🎲]: %d | ", p.getName(), cnt));

        if (p.isFirstMoveMade()) { // 2nd onward move
            if (p.getPosition() + cnt >= board.getSize()) {
                if (endStategy.isGameOver(p, cnt)) { // last move
                    winner = p;
                    isGameOver = true;
                    p.move(p.getPosition() + cnt);
                    String res = "Game Over!! [ '" + winner.getName() + "' WON ]";
                    b.append(res);
                } else {
                    b.append("[ NO MOVE ]");
                }
            } else { // [2.. last - 1]
                int start = p.getPosition();
                // move
                p.move(p.getPosition() + cnt);

                // check for destination obstacle (additional)
                checkForObstracles(b, p);
                b.append(String.format("%d -> %d", start, p.getPosition()));
            }

        } else { // making first move
            if (startStrategy.isValid(p, cnt)) {
                p.setFirstMoveMade();
                int prev = p.getPosition();
                p.move(p.getPosition() + cnt);
                checkForObstracles(b, p);
                b.append(String.format("%d -> %d", prev, p.getPosition()));
            } else {
                b.append("[ NO MOVE ]");
            }
        }

        players.addLast(p);

        b.append("\n");
        String moveString = b.toString();
        System.out.print(moveString);
        return moveString;
    }

    private void checkForObstracles(StringBuffer b, Player p) {
        if (board.containsObstacle(p.getPosition())) {
            b.append(board.getObstacle(p.getPosition()));
            p.move(board.move(p.getPosition()));
        }
    }

    public static class Builder {
        private Deque<Player> players;
        private Board board;
        private GameStartStrategy startStrategy;
        private GameOverStrategy endStategy;
        private RollingStrategy dice;

        public Builder(Board b, GameStartStrategy startStrategy, GameOverStrategy endStategy) {
            this.board = b;
            this.startStrategy = startStrategy;
            this.endStategy = endStategy;
            this.players = new ArrayDeque<>();
            this.dice = new NormalDice();
        }

        public Builder withRollingStategy(RollingStrategy strategy) {
            this.dice = strategy;
            return this;
        }

        public Builder withPlayer(Player p) {
            this.players.add(p);
            return this;
        }

        public Game build() {
            return new Game(this);
        }

    }

    public static AtomicInteger getGameId() {
        return gameId;
    }

    public int getId() {
        return id;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public Player getWinner() {
        return winner;
    }

    public ArrayDeque<Player> getPlayers() {
        return players;
    }

    public Board getBoard() {
        return board;
    }

    public GameStartStrategy getStartStrategy() {
        return startStrategy;
    }

    public GameOverStrategy getEndStategy() {
        return endStategy;
    }

    public RollingStrategy getDice() {
        return dice;
    }
}

public class F {
    public static void main(String[] args) {
        Board b = new Board.Builder(100)
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.SNAKE, 35, 20))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.LADDER, 11, 21))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.SNAKE, 98, 23))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.SNAKE, 89, 56))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.LADDER, 45, 87))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.SNAKE, 78, 3))
                .withObstacle(Obstacle.Factory.createObstacle(ObstacleType.SNAKE, 14, 3))
                .build();

        Game game = new Game.Builder(b, new StartWithSpecialNumberStartegy(6), new ExactGameEndStategy(b))
                .withRollingStategy(new NormalDice())
                .withPlayer(new Player("Piyush"))
                .withPlayer(new Player("Ayush"))
                .build();

        while (!game.isGameOver()) {
            game.play();
        }
    }
}