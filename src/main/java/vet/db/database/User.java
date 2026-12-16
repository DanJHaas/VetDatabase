package vet.db.database;

import at.favre.lib.crypto.bcrypt.BCrypt;
import vet.db.AppState;

import java.io.PipedInputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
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
    //Checks the number is valid for a standard 000-000-0000 number and then
    //it updates the number in the database.
    public static void updatePhoneNumber(int userId,String phoneNumber){
        if (validatePhone(phoneNumber)){
            String sql = "UPDATE users SET phone_number = ? WHERE user_id = ?";
            try (Connection conn = DriverManager.getConnection(Database.dbUrl);
                PreparedStatement stmt = conn.prepareStatement(sql);) {
                stmt.setString(1,phoneNumber);
                stmt.setInt(2,userId);
                stmt.executeUpdate();
                System.out.println("Updated");
            } catch (SQLException e) {
                System.out.println(e);
            }

        }else{
            return;
        }

    }
    public static boolean validatePhone(String phone){
        return phone.matches("\\d{3}-\\d{3}-\\d{4}");
    }
    public static User getUser(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ? ";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1,userId);
            ResultSet rs = stmt.executeQuery();
            return fromRow(rs);
        }
    }
    //Returns a userId for
    public static int getCurrentUserId() throws SQLException {
        String sql="SELECT user_id FROM users WHERE username = ?";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, AppState.getInstance().getUser());
            ResultSet rs = stmt.executeQuery();
            return rs.getInt("user_id");
        }
    }
    public static ArrayList<Integer> getPatients(String username) throws SQLException {
        ArrayList<Integer> patients = new ArrayList<>();
        String sql = "SELECT patient_id FROM patients WHERE user_id = ? ";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1,getCurrentUserId());
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                patients.add(rs.getInt("patient_id"));
            }
        }
        return patients;
    }


    /* is gonna have to be called on every singlue update of a total for a user,
       gonna need a version that updates an invoice as well.
     */
    public static void updateCurrentBill (int userId, double amount){
        double oldAmount = 0;
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement("SELECT current_bill FROM users WHERE user_id = ?");
            PreparedStatement stmt2 = conn.prepareStatement("UPDATE users SET current_bill = ? WHERE user_id = ?")){
            stmt.setInt(1,userId);
            ResultSet rs = stmt.executeQuery();
            oldAmount = rs.getDouble("current_bill");
            stmt2.setDouble(1,oldAmount + amount);
            stmt2.setInt(2,userId);
            stmt2.executeUpdate();

        }catch(SQLException e){
            System.out.println(e);
        }
    }

    public static boolean usernameTaken(String username) {
        String sql = "SELECT EXISTS(SELECT 1 FROM users WHERE username = ? COLLATE NOCASE)";

        try (Connection conn = DriverManager.getConnection(Database.dbUrl);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check username", e);
        }
    }

    public static boolean validEmail(String email) {
        if (email == null) return false;

        String sql = "SELECT ? LIKE '_%@_%.com'";

        try (Connection conn = DriverManager.getConnection(Database.dbUrl);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to validate email", e);
        }
    }
}
