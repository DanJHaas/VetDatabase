package vet.db.pages;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import vet.db.database.Appointment;
import vet.db.database.Database;
import vet.db.database.Patient;
import vet.db.database.User;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;

public class userTabController {
    public Label email;
    public Label username;
    public HBox phoneParent;
    public Label phoneNumber;
    public Label petsLabel;
    public VBox petsList;
    public ListView<Patient> clientPets;
    public Label accountHolder;
    public VBox rightBox;
    public Button addAppointment;
    public Button closeButton;
    public AnchorPane parent;
    public Button addPatient;
    public TextField firstNameField;
    User user;

    /// When opening a new tab launch a FXMLloader and grab this controller to set this field
    /// Will then populate the list of pets and set up the user information.
    /// @param user
    public void setUser(User user){this.user = user;
        username.setText(user.username());
        phoneNumber.setText(user.phoneNumber());
        email.setText(user.email());
        accountHolder.setText(user.firstName() + " " + user.lastName());
        ObservableList<Patient> pets = FXCollections.observableArrayList();

        String sql = "SELECT * FROM patients WHERE user_id = ? ";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1,user.userId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()){
                pets.add(Patient.fromRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        ///Populates just the name of the pet.
        clientPets.setItems(pets);
        clientPets.setCellFactory(c -> new ListCell<>(){
            @Override
            protected void updateItem(Patient patient, boolean empty){
                super.updateItem(patient,empty);
                setText(empty || patient == null ? null : patient.firstName());
            }
        });

    }

    ///gets a list of all appointments and populates the right side of the page.
    /// Inside many of the buttons are set with lambda functions and have been labeled.
    public void populateAppointments() {
        ArrayList<Appointment> appointments = new ArrayList<>();
        Patient selected = clientPets.getSelectionModel().getSelectedItem();
        //if none selected return
        if (selected == null){
            return;
        }
        rightBox.getChildren().clear();
        String sql = "Select * FROM appointments WHERE patient_id = ? ORDER BY date_time";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql);){
            stmt.setInt(1,selected.patientId());
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                appointments.add(Appointment.fromRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        ///This creates a box on the right for every single appointment depending
        ///on the pet selected.
        for (Appointment apt : appointments){
            VBox box = new VBox(10);

            BorderPane dateCost = new BorderPane();

            double aptCost = Appointment.getCost(apt);

            Label bill = new Label(String.format("Bill: $%.2f",aptCost));
            long value = apt.dateTime();

            ///Had to look up how to do this. No idea how it works and might be worth
            ///to change something at some point but this does work.
            LocalDate d = (value < 1_000_000) ? LocalDate.ofEpochDay(value): Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault())
                    .toLocalDate();
            Label date = new Label("Date: " + d );
            dateCost.setLeft(date);
            dateCost.setRight(bill);
            Label description = new Label(apt.summary());
            description.setWrapText(true);
            HBox hbox = new HBox(7);
            Button edit = new Button("Edit");
            Button delete = new Button("Delete");
            Button addInvoice = new Button("Add Invoice");
            hbox.getChildren().addAll(edit,delete,addInvoice);
            box.getChildren().addAll(dateCost,description,hbox);
            box.setStyle("-fx-padding: 10;-fx-background-color: white; -fx-border-color: black; -fx-border-width: .5;");
            VBox.setMargin(box,new Insets(0,0,10,0));
            rightBox.getChildren().add(box);


            ///Handles editing a description for an appointment.
            TextArea newText = new TextArea();
            newText.setWrapText(true);
            edit.setOnAction(c -> {
                int index = box.getChildren().indexOf(description);
                if(index >= 0) {
                    newText.setText(description.getText());
                    box.getChildren().set(index,newText);
                    edit.setText("Confirm");
                }else{
                    description.setText(newText.getText());
                    int textInd = box.getChildren().indexOf(newText);
                    box.getChildren().set(textInd,description);
                    edit.setText("Edit");
                    Appointment.editSummary(apt,description.getText());
                }
            });

            ///handles deletion of an appointment
            delete.setOnAction(c -> {
                //create a popup menu confirmation before we delete an entire appointment.
                BorderPane buttons = new BorderPane();
                buttons.setPrefWidth(200);
                buttons.setPrefHeight(50);
                Button confirm = new Button("Confirm?");
                Button cancel = new Button("Cancel");
                buttons.setLeft(confirm);
                buttons.setRight(cancel);
                Scene newScene = new Scene(buttons);
                Stage popup = new Stage();
                popup.setScene(newScene);

                cancel.setOnAction(l->{
                    popup.close();
                });

                ///
                confirm.setOnAction(f->{
                    String invoiceSQL = "DELETE FROM invoices WHERE appointment_id = ? ";
                    String appointmentSql = "DELETE FROM appointments WHERE appointment_id =?";
                    String getAptCost = "SELECT item_cost FROM invoices WHERE appointment_id = ?";
                    String deleteCostSql = "UPDATE users SET current_bill = current_bill - ? WHERE user_id = ?";
                    try(Connection conn = DriverManager.getConnection(Database.dbUrl);
                        PreparedStatement invoiceStmt = conn.prepareStatement(invoiceSQL);
                        PreparedStatement appointmentStmt = conn.prepareStatement(appointmentSql);
                        PreparedStatement getAptCostStmt = conn.prepareStatement(getAptCost);
                        PreparedStatement deleteCostStmt = conn.prepareStatement(deleteCostSql)) {

                        ///First gets invoice amount and deletes it from user
                        getAptCostStmt.setInt(1,apt.appointmentId());
                        ResultSet rs = getAptCostStmt.executeQuery();
                        double amount = 0;
                        while(rs.next()){
                            amount += rs.getDouble("item_cost");
                        }
                        deleteCostStmt.setDouble(1,amount);
                        deleteCostStmt.setInt(2,user.userId());
                        deleteCostStmt.executeUpdate();

                        ///then deletes invoices and appointment
                        invoiceStmt.setInt(1,apt.appointmentId());
                        invoiceStmt.executeUpdate();

                        appointmentStmt.setInt(1,apt.appointmentId());
                        appointmentStmt.executeUpdate();

                        popup.close();
                        //Could just manually go through the array changing indexes, this is easier.

                        populateAppointments();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                });
                popup.show();
            });

            addInvoice.setOnAction(c -> {
                try {
                    addInvoice(apt,user);
                    bill.setText( String.format("Bill: $%.2f",Appointment.getCost(apt)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }


    ///Adds appointment and reloads the page if date not selected goes to today.
    public void addAppointment(ActionEvent actionEvent) {
        Patient selected = clientPets.getSelectionModel().getSelectedItem();
        if(selected == null){
            return;
        }

        VBox box = new VBox(10);

        BorderPane dateCost = new BorderPane();

        DatePicker date = new DatePicker();
        dateCost.setLeft(date);
        TextArea description = new TextArea();
        description.setWrapText(true);
        HBox hbox = new HBox();
        Button confirm = new Button("Confirm");
        Button delete = new Button("Delete");
        hbox.getChildren().addAll(confirm,delete);
        box.getChildren().addAll(dateCost,description,hbox);
        box.setStyle("-fx-padding: 10;-fx-background-color: white; -fx-border-color: black; -fx-border-width: .5;");
        VBox.setMargin(box,new Insets(0,0,10,0));
        rightBox.getChildren().add(box);
        LocalDate picked = date.getValue();
        //adds the appointment to db and reloads appointments;
        confirm.setOnAction(c->{
            appointmentValidator(picked,description.getText(),selected.patientId());
            populateAppointments();
        });


    }


    ///Helper function for addAppointment that validates the passed data and executes update
    private void appointmentValidator(LocalDate date,String summary,int patientId){
        if (date == null){
            date = LocalDate.now();
        }
        if(summary.isEmpty() || summary.isBlank()){
            return;
        }
        String sql = "INSERT INTO appointments(employee_id,patient_id,summary,date_time) VALUES" +
                " (?,?,?,?)";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1,User.getCurrentUserId());
            stmt.setInt(2,patientId);
            stmt.setString(3,summary);
            stmt.setLong(4,date.toEpochDay());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    /// Closes the tab if you press the close tab button
    /// @param actionEvent
    public void closeTab(ActionEvent actionEvent) {
            TabPane tabPane = getTabPane();


            Tab current = tabPane.getSelectionModel().getSelectedItem();
            tabPane.getTabs().remove(current);
            tabPane.getSelectionModel().select(0);



    }

    /// Functionality for the addPatient Button.
    /// @param actionEvent
    public void addPatient(ActionEvent actionEvent) {
        Stage popup = new Stage();
        VBox vBox = new VBox(10);
        HBox box = new HBox(10);
        Label patientName = new Label("Enter Patient Name: ");
        TextField field = new TextField();
        Button confirm = new Button("Confirm");
        vBox.setAlignment(Pos.CENTER);
        box.setAlignment(Pos.CENTER);
        box.getChildren().addAll(patientName,field);
        vBox.getChildren().addAll(box,confirm);
        Scene scene = new Scene(vBox);
        popup.setScene(scene);
        popup.show();

        confirm.setOnAction(c ->{
            String sql = "INSERT INTO patients(user_id,first_name) VALUES (?,?)";
            try(Connection conn = DriverManager.getConnection(Database.dbUrl);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1,user.userId());
                stmt.setString(2,field.getText());
                stmt.executeUpdate();
                popup.close();
                setUser(user);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });






    }

    /// Adds invoice to appointment.
    /// @param apt
    /// @param user
    /// @throws IOException
    public void addInvoice(Appointment apt,User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vet/db/pages/invoice-popup.fxml"));
        Scene scene = new Scene(loader.load());
        InvoicePopupController controller = loader.getController();
        controller.setFields(apt,user);


        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();

    }
    ///Gets the tabPane
    public TabPane getTabPane(){
        Node node = petsLabel;
        while (node != null && !(node instanceof TabPane)) {
            node = node.getParent();
        }
        return (TabPane) node;
    }
}


