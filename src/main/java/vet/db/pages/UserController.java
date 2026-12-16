package vet.db.pages;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.control.MenuItem;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import vet.db.AppState;
import vet.db.database.*;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.ResourceBundle;



public class UserController implements Initializable {
    private static final AppState appState = AppState.getInstance();


    // define fxids from SceneBuilder
    public ButtonBase btn1;
    public ButtonBase btn2;
    public ButtonBase logOutBtn;
    public Group rootGroup;
    public StackPane rootWindow;
    public VBox apt2;
    public Label username;
    public Label accountHolder;
    public Label petsLabel;
    public Label phoneNumber;
    public Button updatePhone;
    public boolean updatePressed = false;
    public TextField updatePhoneEditor = new TextField();
    public Label email;
    public Label currentTotal;
    public Label displayInfo;
    public VBox petsList;
    public HBox phoneParent;

    // example of adding entries to the expandable boxes
    // under the dropdown example tab
    // see buttons in the initialize() function below
    /*private TitledPane makePane() {
        TitledPane tp = new TitledPane();
        AnchorPane ap = new AnchorPane();
        Button btn = new Button("The Fun");

        ap.getChildren().add(btn);
        tp.setExpanded(false);
        tp.setFont(Font.font("Ariel", FontWeight.BOLD, 24.0));
        tp.setText("test");
        tp.setContent(ap);
        return tp;
    }*/




    // handles scaling the window
    private void updateScale() {
        // stretchy window, but looks good when maximized
        double w = rootGroup.getLayoutBounds().getWidth();
        double h = rootGroup.getLayoutBounds().getHeight();

        rootGroup.setScaleX(rootWindow.getWidth() / w);
        rootGroup.setScaleY(rootWindow.getHeight() / h);
    }

    /**
     * This is easier than defining a method for each button.
     * Objects that can use this method are:
     * {@link ButtonBase}, {@link ChoiceBox}, {@link ComboBoxBase},
     * {@link ContextMenu}, {@link MenuItem}, {@link TextField}
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        rootWindow.widthProperty().addListener((_, _, _) -> updateScale());
        rootWindow.heightProperty().addListener((_, _, _) -> updateScale());
        try {
            createAppointmentCards();
            populateOverviewPage();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        logOutBtn.setOnAction(_ -> appState.logout());

    }

    //grabs all appointments for a user that logs in.
    public ArrayList<Appointment> getAppointments(int patientId) throws SQLException {

        ArrayList<Appointment> result = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE patient_id = ?";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql);){
            stmt.setInt(1,patientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()){
                result.add(new Appointment(
                        rs.getInt("appointment_id"),
                        rs.getInt("employee_id"),
                        rs.getInt("patient_id"),
                        rs.getString("summary"),
                        rs.getLong("date_time")
                ));
            }
        }
        System.out.println(result);
        return result;

    }

    public void createAppointmentCards() throws SQLException {

        ArrayList<Integer> patients = User.getPatients(appState.getUser());
        for (int i : patients) {
            TitledPane tp = new TitledPane();
            VBox vbox = new VBox(10);
            //Create all the information ie;
            ArrayList<Appointment> appointments = getAppointments(i);
            for(Appointment apt : appointments){
                HBox hbox = new HBox(15);
                VBox leftBox = new VBox();
                VBox rightBox = new VBox();

                long value = apt.dateTime();

                LocalDate d = (value < 1_000_000)
                        ? LocalDate.ofEpochDay(value)
                        : Instant.ofEpochMilli(value)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                Label date = new Label("Date: " + d);
                Label description = new Label("Appointment Description: " + apt.summary());
                User emp = Employee.getEmployee(apt.employeeId());
                Label employee = new Label("Attending Employee: " + emp.firstName() + " " +
                        emp.lastName());

                Button invoice = new Button("Appointment Invoice");

                rightBox.getChildren().add(invoice);
                leftBox.getChildren().addAll(date,description,employee);
                hbox.getChildren().addAll(leftBox,rightBox);
                hbox.setStyle("-fx-background-color: white; -fx-border-color: gray; -fx-border-width: 4; -fx-border-style: solid;");
                vbox.getChildren().add(hbox);


                //TODO::Make a html printable popup of a invoice and a version for a total invoice for overview.
                invoice.setOnAction(event -> {
                    //open a popup window to a invoice
                    //1)create a invoice fxml
                    //2)create a invoiceFxml controller
                    //3)pass it an invoice record to handle all of the query/info
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/vet/db/pages/invoice-popup.fxml"));
                    Scene scene = null;
                    try {
                        scene = new Scene(loader.load());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    Stage stage = new Stage();
                    stage.setScene(scene);
                    stage.show();
                });
            }


            tp.setExpanded(false);
            tp.setFont(Font.font("Ariel", FontWeight.BOLD, 24.0));
            tp.setText(Patient.getPatientName(i));
            tp.setContent(vbox);
            apt2.getChildren().add(tp);
        }

        }

    public void populateOverviewPage() throws SQLException{
        User user = User.getUser( User.getCurrentUserId());
        username.setText(user.username());
        accountHolder.setText(user.firstName() + " " + user.lastName());
        phoneNumber.setText(user.phoneNumber());
        email.setText(user.email());
        currentTotal.setText(String.format("$%.2f",user.currentBill()));

        //initiate list to get the pets.
        ArrayList<Integer> idList = User.getPatients(appState.getUser());
        for (int id : idList){
            Label label = new Label(Patient.getPatientName(id));
            label.prefWidthProperty().bind(petsList.widthProperty().multiply(2.0 / 3.0));
            label.setMaxWidth(Region.USE_PREF_SIZE);
            label.setStyle("-fx-background-color: #f0f0f0; " +
                    "-fx-border-color: black; " +
                    "-fx-border-style: solid; " +
                    "-fx-border-width: 2; " +
                    "-fx-font-weight: bold; " +
                    "-fx-padding: 10;");
            petsList.getChildren().add(label);
        }




    }

    /*Very simply lets user update their phone number. Could add a second number later.
     Currently it double validates the phone number( checks again in updatePhoneNumber
     */
    public void updatePhone(ActionEvent actionEvent) throws SQLException {
        if(!updatePressed) {
            updatePressed = true;
            updatePhoneEditor.setText(phoneNumber.getText());
            int index = phoneParent.getChildren().indexOf(phoneNumber);
            phoneParent.getChildren().set(index,updatePhoneEditor);
            updatePhone.setText("Confirm");
        }else{
            if(User.validatePhone(updatePhoneEditor.getText())){
                //Run a update query and change the phone number.
                User.updatePhoneNumber(User.getCurrentUserId(),updatePhoneEditor.getText());
                phoneNumber.setText(updatePhoneEditor.getText());
                updatePressed = false;
                int index = phoneParent.getChildren().indexOf(updatePhoneEditor);
                phoneParent.getChildren().set(index,phoneNumber);
                updatePhone.setText("Update");
            }else{
                updatePhoneEditor.clear();
                updatePhoneEditor.setPromptText("000-000-0000");
            }

        }

    }

}


