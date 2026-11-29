package vet.db.database;

import java.sql.ResultSet;
import java.sql.SQLException;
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



}
