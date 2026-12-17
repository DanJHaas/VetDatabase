package vet.db.database;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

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

    public static void showReceipt(Appointment apt) {
        String sql = """
            SELECT COALESCE(it.item_name, i.description, 'Service') AS name,
                   MAX(COALESCE(i.items_used, 1), 1) AS qty,
                   i.item_cost AS price
            FROM invoices i
            LEFT JOIN items it ON it.item_id = i.item_id
            WHERE i.appointment_id = ?
            ORDER BY i.invoice_id
            """;

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);
        grid.setPadding(new Insets(20));

        ColumnConstraints nameCol = new ColumnConstraints();
        nameCol.setHgrow(Priority.ALWAYS);
        ColumnConstraints qtyCol = new ColumnConstraints();
        qtyCol.setHalignment(HPos.RIGHT);
        ColumnConstraints costCol = new ColumnConstraints();
        costCol.setHalignment(HPos.RIGHT);
        grid.getColumnConstraints().addAll(nameCol, qtyCol, costCol);

        String bold = "-fx-font-weight: bold;";
        Label itemHeader = new Label("Item");
        Label qtyHeader = new Label("Qty");
        Label costHeader = new Label("Cost");
        itemHeader.setStyle(bold);
        qtyHeader.setStyle(bold);
        costHeader.setStyle(bold);
        grid.addRow(0, itemHeader, qtyHeader, costHeader);
        grid.add(new Separator(), 0, 1, 3, 1);

        int row = 2;
        double total = 0;
        try (Connection conn = DriverManager.getConnection(Database.dbUrl);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, apt.appointmentId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int qty = rs.getInt("qty");
                double cost = rs.getDouble("price") * qty;
                total += cost;

                Label name = new Label(rs.getString("name"));
                name.setWrapText(true);
                grid.addRow(row++, name,
                        new Label(String.valueOf(qty)),
                        new Label(String.format("$%.2f", cost)));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        grid.add(new Separator(), 0, row++, 3, 1);
        Label totalText = new Label("TOTAL");
        Label totalCost = new Label(String.format("$%.2f", total));
        totalText.setStyle(bold);
        totalCost.setStyle(bold);
        grid.add(totalText, 0, row);
        grid.add(totalCost, 2, row);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);

        Stage stage = new Stage();
        stage.setTitle("Receipt");
        stage.setScene(new Scene(scroll, 450, 400));
        stage.show();
    }

}
