package _BaiTapLon;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAL {
    private static final String DB_ConnectString = "jdbc:sqlite:problem.db";

    public static void initDatabase() throws Exception {
        Class.forName("org.sqlite.JDBC");
        try (Connection conn = DriverManager.getConnection(DB_ConnectString);
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS problems ("
                       + "id integer PRIMARY KEY AUTOINCREMENT, "
                       + "description text NOT NULL, "
                       + "input_format text NULL, "
                       + "output_format text NULL);";
            stmt.execute(sql);
        }
    }

    public static void insertProblem(String desc, String in, String out) throws Exception {
        String sql = "INSERT INTO problems(description, input_format, output_format) VALUES(?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_ConnectString);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, desc);
            pstmt.setString(2, in);
            pstmt.setString(3, out);
            pstmt.executeUpdate();
        }
    }

    public static List<Problem> getAllProblems() throws Exception {
        List<Problem> list = new ArrayList<>();
        String sql = "SELECT * FROM problems";
        try (Connection conn = DriverManager.getConnection(DB_ConnectString);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Problem(
                    rs.getInt("id"),
                    rs.getString("description"),
                    rs.getString("input_format"),
                    rs.getString("output_format")
                ));
            }
        }
        return list;
    }

    public static void updateProblem(int id, String desc, String in, String out) throws Exception {
        String sql = "UPDATE problems SET description = ?, input_format = ?, output_format = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_ConnectString);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, desc);
            pstmt.setString(2, in);
            pstmt.setString(3, out);
            pstmt.setInt(4, id);
            pstmt.executeUpdate();
        }
    }

    public static void deleteProblem(int id) throws Exception {
        String sql = "DELETE FROM problems WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_ConnectString);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}