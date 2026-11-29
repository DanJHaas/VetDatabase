package vet.db.database;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public record User(int userId, int clinicId, String firstName, String lastName, String username, String passwordHash, String phoneNumber, String email, double currentBill) {

    private static final String prompt = "insert into users(clinic_id, first_name, last_name, username, password_hash, phone_number, email, current_bill) values ('%d', '%s', '%s', '%s', '%s', '%s', '%s', '%f');";

    public static User fromRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getInt("clinic_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("phone_number"),
                rs.getString("email"),
                rs.getDouble("current_bill")
        );
    }

    public static void add(int clinicId, String firstName, String lastName, String username, String password, String phoneNumber, String email, double currentBill) {

        byte[] hash = BCrypt.with(BCrypt.Version.VERSION_2Y).hash(12, password.getBytes(StandardCharsets.UTF_8));
        String storedHash = new String(hash, StandardCharsets.UTF_8);

        Database.update(String.format(Locale.ROOT, prompt, clinicId, firstName, lastName, username, storedHash, phoneNumber, email, currentBill));
    }


    public static boolean verifyPassword(String username, String password) {
        List<User> users = Database.query(String.format("SELECT * FROM users WHERE username = '%s';", username), User::fromRow);

        if(users.size() != 1) {
            System.out.println("[PASSWORD] got none or multiple users");
            return false;
        }

        BCrypt.Result result = BCrypt.verifyer(BCrypt.Version.VERSION_2Y).verify(password.getBytes(StandardCharsets.UTF_8), users.getFirst().passwordHash.getBytes(StandardCharsets.UTF_8));
        return result.verified;
    }

    public static boolean isEmployee(String username) {
        List<Employee> employees = Database.query(String.format("SELECT * FROM employees JOIN users ON employees.user_id = users.user_id WHERE username = '%s';", username), Employee::fromRow);

        if(employees.size() != 1) {
            System.out.println("[EMPLOYEE] got none or multiple users");
            return false;
        }

        return true;
    }
}
