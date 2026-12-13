import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC helper for saving maze game results in MySQL.
 * Update DB_USER and DB_PASSWORD according to your MySQL installation.
 */
public class DatabaseManager {
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/maze_game?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "YOUR_MYSQL_PASSWORD";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public void createTableIfNeeded() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS game_results (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "player_name VARCHAR(60) NOT NULL, " +
                "maze_rows INT NOT NULL, " +
                "maze_cols INT NOT NULL, " +
                "player_moves INT NOT NULL, " +
                "user_visited_cells INT NOT NULL, " +
                "bfs_path_length INT NOT NULL, " +
                "bfs_visited_cells INT NOT NULL, " +
                "bfs_time_ns BIGINT NOT NULL, " +
                "dfs_path_length INT NOT NULL, " +
                "dfs_visited_cells INT NOT NULL, " +
                "dfs_time_ns BIGINT NOT NULL, " +
                "played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    public void saveGameResult(String playerName, int rows, int cols,
                               int moves, int userVisited,
                               int bfsLength, int bfsVisited, long bfsTime,
                               int dfsLength, int dfsVisited, long dfsTime)
                               throws SQLException {
        String sql = "INSERT INTO game_results " +
                "(player_name, maze_rows, maze_cols, player_moves, user_visited_cells, " +
                "bfs_path_length, bfs_visited_cells, bfs_time_ns, " +
                "dfs_path_length, dfs_visited_cells, dfs_time_ns) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.setInt(2, rows);
            ps.setInt(3, cols);
            ps.setInt(4, moves);
            ps.setInt(5, userVisited);
            ps.setInt(6, bfsLength);
            ps.setInt(7, bfsVisited);
            ps.setLong(8, bfsTime);
            ps.setInt(9, dfsLength);
            ps.setInt(10, dfsVisited);
            ps.setLong(11, dfsTime);
            ps.executeUpdate();
        }
    }

    public void showRecentResults() throws SQLException {
        String sql = "SELECT player_name, maze_rows, maze_cols, player_moves, " +
                "bfs_path_length, dfs_path_length, played_at " +
                "FROM game_results ORDER BY id DESC LIMIT 10";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n========== RECENT SAVED RESULTS ==========");
            if (!rs.isBeforeFirst()) {
                System.out.println("No saved games yet.");
                return;
            }
            while (rs.next()) {
                System.out.println(
                    rs.getString("player_name") +
                    " | Maze: " + rs.getInt("maze_rows") + "x" + rs.getInt("maze_cols") +
                    " | Your moves: " + rs.getInt("player_moves") +
                    " | BFS: " + rs.getInt("bfs_path_length") +
                    " | DFS: " + rs.getInt("dfs_path_length") +
                    " | " + rs.getTimestamp("played_at"));
            }
        }
    }
}
