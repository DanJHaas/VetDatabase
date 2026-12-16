package vet.db.database;

import java.sql.*;
import java.util.Locale;

public record Appointment(int appointmentId, int employeeId, int patientId, String summary, long dateTime) {

    private static final String prompt = "insert into appointments(employee_id, patient_id, summary, date_time) values ('%d', '%d', '%s', '%d');";

    public static Appointment fromRow(ResultSet rs) throws SQLException {
        return new Appointment(
                rs.getInt("appointment_id"),
                rs.getInt("employee_id"),
                rs.getInt("patient_id"),
                rs.getString("summary"),
                rs.getLong("date_time")
        );
    }

    public static void add(int employee_id, int patient_id, String summary, long date_time) {
        Database.update(String.format(Locale.ROOT, prompt, employee_id, patient_id, summary, date_time));
    }

    public static double getCost(Appointment appointment){
        String sql = "SELECT item_cost FROM invoices WHERE appointment_id = ?";
        double cost = 0;
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1,appointment.appointmentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()){
                cost += rs.getDouble("item_cost");
            }
        } catch (SQLException e) {
            System.out.println("Error in accessing appoinment Invoices");
        }
        return cost;
    }

    public static void editSummary(Appointment apt, String summary){
        String sql = "UPDATE appointments SET summary = ? WHERE appointment_id = ?";
        try (Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1,summary);
            stmt.setInt(2,apt.appointmentId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}