package vet.db.database;

import java.sql.*;
import java.util.Locale;

public record Employee(int employeeId, int userId, String schedule) {

    private static final String prompt = "insert into employees(user_id, schedule) values ('%d', '%s');";

    public static Employee fromRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("employee_id"),
                rs.getInt("user_id"),
                rs.getString("schedule")
        );
    }
    public static void add(int userId, String schedule) {
        Database.update(String.format(Locale.ROOT, prompt, userId, schedule));
    }

    public static User getEmployee(int employeeId) throws SQLException {
        String sql = "SELECT user_id FROM employees WHERE employee_id = ?";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1,employeeId);
            ResultSet rs = stmt.executeQuery();
            return User.getUser(rs.getInt("user_id"));
        }
    }




}
