package service;

import java.sql.*;

public class DBService {

    private static final String URL = "jdbc:sqlite:scheduler.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS results (" +
                "algorithm TEXT, " +
                "avg_wt REAL, " +
                "avg_tat REAL, " +
                "run_time DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void saveResult(String algo, double wt, double tat) throws SQLException {
        String sql = "INSERT INTO results (algorithm, avg_wt, avg_tat) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, algo);
            ps.setDouble(2, wt);
            ps.setDouble(3, tat);

            ps.executeUpdate();
        }
    }

    public ResultSet getResults() throws SQLException {
        Connection conn = connect();
        Statement stmt = conn.createStatement();
        return stmt.executeQuery("SELECT * FROM results");
    }
}