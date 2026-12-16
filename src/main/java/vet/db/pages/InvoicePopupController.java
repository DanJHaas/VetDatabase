package vet.db.pages;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import vet.db.database.Appointment;
import vet.db.database.Database;
import vet.db.database.User;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InvoicePopupController {
    public TextField invoiceDescription;
    public TextField serviceCost;
    public Button submitInvoice;
    public Label errorLabel;
    public Appointment apt;
    public User user;

    public void setFields(Appointment apt, User user){this.apt = apt; this.user = user;}

    public void submitInvoice(ActionEvent actionEvent) {
        String description = invoiceDescription.getText();
        Double invoiceCost = 0.0;
        try{
            invoiceCost = Double.parseDouble(serviceCost.getText());
        }catch (NumberFormatException e){
            errorLabel.setText("Please only enter a valid number");
        }
        if(invoiceCost <= 0 || invoiceCost.isNaN()){
            errorLabel.setText("Please only enter a valid number");
            return;
        }

        ///Sql
        String sql = "INSERT INTO invoices(appointment_id,description,item_cost) VALUES " +
                "(?,?,?)";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1,apt.appointmentId());
            stmt.setString(2,description);
            stmt.setDouble(3,invoiceCost);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        User.updateCurrentBill(user.userId(),invoiceCost);
        Stage stage = (Stage) errorLabel.getScene().getWindow();
        stage.close();


    }
}
