import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("==============================");
            System.out.println("   INTERACTIVE MAZE GENERATOR");
            System.out.println("==============================");

            System.out.print("Enter number of rows (2-30): ");
            int rows = sc.nextInt();
            System.out.print("Enter number of columns (2-30): ");
            int cols = sc.nextInt();

            if (rows < 2 || cols < 2 || rows > 30 || cols > 30) {
                System.out.println("Please enter dimensions between 2 and 30.");
                return;
            }

            sc.nextLine(); // consume the newline after dimensions
            System.out.print("Enter player name: ");
            String playerName = sc.nextLine().trim();
            if (playerName.isEmpty()) playerName = "Player";

            // Connect to MySQL. If the database is unavailable, the maze game still runs.
            DatabaseManager database = new DatabaseManager();
            boolean databaseReady = false;
            try {
                database.createTableIfNeeded();
                databaseReady = true;
                System.out.println("MySQL database connected successfully!");
            } catch (Exception dbError) {
                System.out.println("Database connection unavailable: " + dbError.getMessage());
                System.out.println("Game will continue, but this result cannot be saved.");
            }

            Maze maze = new Maze(rows, cols);
            MazeGenerator generator = new MazeGenerator(maze);
            generator.generateMaze();

            MazeRenderer renderer = new MazeRenderer();
            int playerRow = 0, playerCol = 0, moves = 0;
            boolean[][] userVisited = new boolean[rows][cols];
            userVisited[0][0] = true;

            System.out.println("\nMaze generated! Find your way from S to E.");
            renderer.displayMaze(maze, null, playerRow, playerCol, userVisited);
            System.out.println("\nControls: W = Up, A = Left, S = Down, D = Right");
            System.out.println("Enter Q to quit the game.");

            while (playerRow != rows - 1 || playerCol != cols - 1) {
                System.out.print("\nYour move: ");
                String input = sc.next().toUpperCase();
                char move = input.charAt(0);

                if (move == 'Q') {
                    System.out.println("Game quit. You did not reach the exit.");
                    return;
                }

                int newRow = playerRow, newCol = playerCol;
                Cell current = maze.getCell(playerRow, playerCol);

                if (move == 'W') newRow--;
                else if (move == 'S') newRow++;
                else if (move == 'A') newCol--;
                else if (move == 'D') newCol++;
                else {
                    System.out.println("Invalid key! Use W, A, S, D or Q.");
                    continue;
                }

                boolean valid = newRow >= 0 && newRow < rows &&
                               newCol >= 0 && newCol < cols;

                if (valid) {
                    if (move == 'W' && current.hasTopWall()) valid = false;
                    if (move == 'S' && current.hasBottomWall()) valid = false;
                    if (move == 'A' && current.hasLeftWall()) valid = false;
                    if (move == 'D' && current.hasRightWall()) valid = false;
                }

                if (!valid) {
                    System.out.println("Can't move there! A wall is blocking you.");
                } else {
                    playerRow = newRow;
                    playerCol = newCol;
                    moves++;
                    userVisited[playerRow][playerCol] = true;
                    System.out.println("Move accepted! Total moves: " + moves);
                }

                renderer.displayMaze(maze, null, playerRow, playerCol, userVisited);
            }

            System.out.println("\n🎉 CONGRATULATIONS! You reached the exit!");
            int visitedCells = countVisited(userVisited);
            System.out.println("Your total moves: " + moves);
            System.out.println("Unique cells visited: " + visitedCells);

            System.out.println("\nNow the computer will solve the maze...");
            PathFinder finder = new PathFinder(maze);

            long bfsStart = System.nanoTime();
            ArrayList<Cell> bfsPath = finder.findPath();
            long bfsTime = System.nanoTime() - bfsStart;

            long dfsStart = System.nanoTime();
            ArrayList<Cell> dfsPath = finder.findDFSPath();
            long dfsTime = System.nanoTime() - dfsStart;

            System.out.println("\n========== BFS SHORTEST PATH ==========");
            renderer.displayMaze(maze, bfsPath);
            System.out.println("BFS path length: " + (bfsPath.size() - 1) + " moves");
            System.out.println("BFS visited cells: " + finder.getBfsVisitedCount());
            System.out.println("BFS execution time: " + bfsTime + " ns");

            System.out.println("\n========== DFS VALID PATH ==========");
            renderer.displayMaze(maze, dfsPath);
            System.out.println("DFS path length: " + (dfsPath.size() - 1) + " moves");
            System.out.println("DFS visited cells: " + finder.getDfsVisitedCount());
            System.out.println("DFS execution time: " + dfsTime + " ns");

            System.out.println("\n========== COMPARISON ==========");
            System.out.println("Your moves:       " + moves);
            System.out.println("BFS shortest:     " + (bfsPath.size() - 1));
            System.out.println("DFS path length:  " + (dfsPath.size() - 1));
            if (moves == bfsPath.size() - 1)
                System.out.println("Amazing! You found a shortest path!");
            else
                System.out.println("You used " + (moves - (bfsPath.size() - 1)) +
                                   " extra moves compared with BFS.");

            if (databaseReady) {
                try {
                    database.saveGameResult(
                        playerName, rows, cols, moves, visitedCells,
                        bfsPath.size() - 1, finder.getBfsVisitedCount(), bfsTime,
                        dfsPath.size() - 1, finder.getDfsVisitedCount(), dfsTime
                    );
                    System.out.println("\nYour game result has been saved to MySQL!");
                    database.showRecentResults();
                } catch (Exception dbError) {
                    System.out.println("Could not save/show database results: " + dbError.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("Invalid input! Please enter valid values.");
        } finally {
            sc.close();
        }
    }

    private static int countVisited(boolean[][] visited) {
        int count = 0;
        for (int i = 0; i < visited.length; i++) {
            for (int j = 0; j < visited[i].length; j++) {
                if (visited[i][j]) count++;
            }
        }
        return count;
    }
}