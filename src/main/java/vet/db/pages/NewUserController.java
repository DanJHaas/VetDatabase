package vet.db.pages;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import vet.db.database.Database;
import vet.db.database.User;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class NewUserController {
    public TextField firstNameField;
    public TextField lastNameField;
    public TextField phoneField;
    public TextField emailField;
    public TextField userField;
    public Button confirm;
    public Label errorLabel;
    public Button addNewPet;
    public VBox newPatientBox;
    public TextField passwordField;

    private ArrayList<String> pets = new ArrayList<>();

    /// This checks every parameter in the new-user.fxml page and verifies it
    /// breaking if an error occurs and sending the error message to the
    /// error label. Should check for no duplicate info for fields like username
    ///
    /// @param actionEvent
    public void confirm(ActionEvent actionEvent) {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String phoneNumber = phoneField.getText();
        String email = emailField.getText();
        String username = userField.getText();
        String pass = passwordField.getText();

        if(firstName.isBlank()){
            errorLabel.setText("Invalid First Name");
            return;
        }
        if(lastName.isBlank()){
            errorLabel.setText("Invalid Last Name");
            return;
        }
        if(phoneNumber.isBlank() || !User.validatePhone(phoneNumber)){
            errorLabel.setText("Invalid Phone Number");
            return;
        }
        //TODO:: Write a email validator that checks email ends in @ and .com
        if(email.isBlank()){
            errorLabel.setText("Invalid Email");
            return;
        }
        /*TODO:: Write a validator that querys the db for a username that is the same
            :returning false if it finds it. */
        if(username.isBlank()){
            errorLabel.setText("Invalid Username");
            return;
        }
        if(pass == null){
            errorLabel.setText("Invalid Password");
            return;
        }else{
        }
        /*String sql = "INSERT INTO users(first_name,last_name,username,";
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement()) {
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }*/


    }


    /// Creates a field to enter a pets name and on the confirmUser button it will
    /// go through all the names and add them as patients tied to the user.
    /// @param actionEvent
    public void addNewPet(ActionEvent actionEvent) {
        AtomicInteger petNameIndex = new AtomicInteger(-1);
        VBox box = new VBox(10);
        HBox box2 = new HBox(5);
        HBox box3 = new HBox(5);
        box.setStyle(
                "-fx-border-color: #888888;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 6;" +
                        "-fx-padding: 15;" +
                        "-fx-font-size: 16px;"
        );
        ///create first row
        Label petLabel = new Label("Patient Name:");
        TextField petField = new TextField();
        box2.getChildren().addAll(petLabel,petField);
        ///create second row
        Button confirm = new Button("Confirm");
        Button cancel = new Button("Cancel");
        box3.getChildren().addAll(confirm,cancel);
        box.getChildren().addAll(box2,box3);
        newPatientBox.getChildren().add(box);

        ///Capitalizies the first letter. and accepts the name if not left blank.
        confirm.setOnAction(c->{
            String name = petField.getText();
            if(name != null || !name.isBlank()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
                Label confirmedPet = new Label(name);
                box2.getChildren().set(1, confirmedPet);
                confirm.setVisible(false);
                pets.add(name);
                petNameIndex.set(pets.size() - 1);
            }
        });

        cancel.setOnAction(c ->{
            if(petNameIndex.get() >= 0){
                pets.remove(petNameIndex.get());
            }
            newPatientBox.getChildren().remove(box);
        });



        
    }
}
