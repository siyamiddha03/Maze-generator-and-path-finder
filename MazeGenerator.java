import java.util.ArrayList;
import java.util.Random;

public class MazeGenerator {
    private Maze maze;
    private Random random;

    public MazeGenerator(Maze maze) {
        this.maze = maze;
        random = new Random();
    }

    public void generateMaze() {
        ArrayList<Cell> stack = new ArrayList<>();
        Cell start = maze.getCell(0, 0);
        start.setVisited(true);
        stack.add(start);

        while (!stack.isEmpty()) {
            Cell current = stack.get(stack.size() - 1);
            ArrayList<Cell> neighbors = getUnvisitedNeighbors(current);

            if (!neighbors.isEmpty()) {
                Cell next = neighbors.get(random.nextInt(neighbors.size()));
                removeWall(current, next);
                next.setVisited(true);
                stack.add(next);
            } else {
                stack.remove(stack.size() - 1);
            }
        }
    }

    private ArrayList<Cell> getUnvisitedNeighbors(Cell cell) {
        ArrayList<Cell> neighbors = new ArrayList<>();
        int r = cell.getRow();
        int c = cell.getCol();

        if (r > 0 && !maze.getCell(r - 1, c).isVisited())
            neighbors.add(maze.getCell(r - 1, c));
        if (r < maze.getRows() - 1 && !maze.getCell(r + 1, c).isVisited())
            neighbors.add(maze.getCell(r + 1, c));
        if (c > 0 && !maze.getCell(r, c - 1).isVisited())
            neighbors.add(maze.getCell(r, c - 1));
        if (c < maze.getCols() - 1 && !maze.getCell(r, c + 1).isVisited())
            neighbors.add(maze.getCell(r, c + 1));

        return neighbors;
    }

    private void removeWall(Cell current, Cell next) {
        int rowDiff = next.getRow() - current.getRow();
        int colDiff = next.getCol() - current.getCol();

        if (rowDiff == -1) {
            current.removeTopWall();
            next.removeBottomWall();
        } else if (rowDiff == 1) {
            current.removeBottomWall();
            next.removeTopWall();
        } else if (colDiff == -1) {
            current.removeLeftWall();
            next.removeRightWall();
        } else if (colDiff == 1) {
            current.removeRightWall();
            next.removeLeftWall();
        }
    }
}