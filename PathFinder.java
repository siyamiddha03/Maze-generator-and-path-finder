import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

public class PathFinder {
    private Maze maze;
    private int bfsVisitedCount;
    private int dfsVisitedCount;

    public PathFinder(Maze maze) {
        this.maze = maze;
    }

    // Breadth First Search (BFS): guarantees a shortest path in an unweighted maze.
    public ArrayList<Cell> findPath() {
        int rows = maze.getRows(), cols = maze.getCols();
        boolean[][] visited = new boolean[rows][cols];
        Cell[][] parent = new Cell[rows][cols];
        Queue<Cell> queue = new LinkedList<>();
        Cell start = maze.getCell(0, 0);
        Cell end = maze.getCell(rows - 1, cols - 1);

        queue.add(start);
        visited[0][0] = true;
        bfsVisitedCount = 1;

        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            if (current == end) break;
            int r = current.getRow(), c = current.getCol();

            if (!current.hasTopWall() && r > 0)
                visit(r - 1, c, current, visited, parent, queue, true);
            if (!current.hasBottomWall() && r < rows - 1)
                visit(r + 1, c, current, visited, parent, queue, true);
            if (!current.hasLeftWall() && c > 0)
                visit(r, c - 1, current, visited, parent, queue, true);
            if (!current.hasRightWall() && c < cols - 1)
                visit(r, c + 1, current, visited, parent, queue, true);
        }
        return reconstructPath(end, parent, visited);
    }

    // Depth First Search (DFS): finds a valid path, not necessarily shortest in general.
    public ArrayList<Cell> findDFSPath() {
        int rows = maze.getRows(), cols = maze.getCols();
        boolean[][] visited = new boolean[rows][cols];
        Cell[][] parent = new Cell[rows][cols];
        Stack<Cell> stack = new Stack<>();
        Cell start = maze.getCell(0, 0);
        Cell end = maze.getCell(rows - 1, cols - 1);

        stack.push(start);
        visited[0][0] = true;
        dfsVisitedCount = 1;

        while (!stack.isEmpty()) {
            Cell current = stack.pop();
            if (current == end) break;
            int r = current.getRow(), c = current.getCol();

            // Reverse order is used because Stack is LIFO.
            if (!current.hasTopWall() && r > 0)
                dfsVisit(r - 1, c, current, visited, parent, stack);
            if (!current.hasBottomWall() && r < rows - 1)
                dfsVisit(r + 1, c, current, visited, parent, stack);
            if (!current.hasLeftWall() && c > 0)
                dfsVisit(r, c - 1, current, visited, parent, stack);
            if (!current.hasRightWall() && c < cols - 1)
                dfsVisit(r, c + 1, current, visited, parent, stack);
        }
        return reconstructPath(end, parent, visited);
    }

    private void visit(int row, int col, Cell current, boolean[][] visited,
                       Cell[][] parent, Queue<Cell> queue, boolean countBfs) {
        if (!visited[row][col]) {
            visited[row][col] = true;
            Cell next = maze.getCell(row, col);
            parent[row][col] = current;
            queue.add(next);
            if (countBfs) bfsVisitedCount++;
        }
    }

    private void dfsVisit(int row, int col, Cell current, boolean[][] visited,
                         Cell[][] parent, Stack<Cell> stack) {
        if (!visited[row][col]) {
            visited[row][col] = true;
            Cell next = maze.getCell(row, col);
            parent[row][col] = current;
            stack.push(next);
            dfsVisitedCount++;
        }
    }

    private ArrayList<Cell> reconstructPath(Cell end, Cell[][] parent, boolean[][] visited) {
        ArrayList<Cell> path = new ArrayList<>();
        if (!visited[end.getRow()][end.getCol()]) return path;

        Cell current = end;
        while (current != null) {
            path.add(0, current);
            current = parent[current.getRow()][current.getCol()];
        }
        return path;
    }

    public int getBfsVisitedCount() { return bfsVisitedCount; }
    public int getDfsVisitedCount() { return dfsVisitedCount; }
}