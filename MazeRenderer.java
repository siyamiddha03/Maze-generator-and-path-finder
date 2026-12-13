import java.util.ArrayList;

public class MazeRenderer {
    public void displayMaze(Maze maze, ArrayList<Cell> path) {
        displayMaze(maze, path, -1, -1, null);
    }

    public void displayMaze(Maze maze, ArrayList<Cell> path,
                           int playerRow, int playerCol, boolean[][] userVisited) {
        int rows = maze.getRows();
        int cols = maze.getCols();
        boolean[][] pathMap = new boolean[rows][cols];

        if (path != null) {
            for (Cell cell : path) {
                pathMap[cell.getRow()][cell.getCol()] = true;
            }
        }

        System.out.println();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Cell cell = maze.getCell(i, j);
                System.out.print("+");
                System.out.print(cell.hasTopWall() ? "---" : "   ");
            }
            System.out.println("+");

            for (int j = 0; j < cols; j++) {
                Cell cell = maze.getCell(i, j);
                System.out.print(cell.hasLeftWall() ? "|" : " ");

                if (i == playerRow && j == playerCol) {
                    System.out.print(" P ");
                } else if (i == 0 && j == 0) {
                    System.out.print(" S ");
                } else if (i == rows - 1 && j == cols - 1) {
                    System.out.print(" E ");
                } else if (pathMap[i][j]) {
                    System.out.print(" * ");
                } else if (userVisited != null && userVisited[i][j]) {
                    System.out.print(" . ");
                } else {
                    System.out.print("   ");
                }
            }
            System.out.println(maze.getCell(i, cols - 1).hasRightWall() ? "|" : " ");
        }

        for (int j = 0; j < cols; j++) {
            Cell cell = maze.getCell(rows - 1, j);
            System.out.print("+");
            System.out.print(cell.hasBottomWall() ? "---" : "   ");
        }
        System.out.println("+");
        System.out.println("S = Start | E = Exit | P = Your position | . = Visited cells | * = Solution path");
    }
}