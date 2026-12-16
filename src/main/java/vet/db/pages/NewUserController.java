package vet.db.pages;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import vet.db.database.Database;
import vet.db.database.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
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
    ///It then goes through and adds a patient to the user for each patient added
    /// in the right menu.
    /// @param actionEvent
    public void confirm(ActionEvent actionEvent) throws SQLException, IOException {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String phoneNumber = phoneField.getText();
        String email = emailField.getText();
        String username = userField.getText();
        String pass = passwordField.getText();
        String storedHash;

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

        if(email.isBlank() || !User.validEmail(email)){
            errorLabel.setText("Invalid Email");
            return;
        }
        if(username.isBlank()){
            errorLabel.setText("Invalid Username");
            return;
        }else if(User.usernameTaken(username)){
            errorLabel.setText("Username Taken");
            return;
        }
        if(pass == null){
            errorLabel.setText("Invalid Password");
            return;
        }else{
            byte[] hash = BCrypt.with(BCrypt.Version.VERSION_2Y).hash(12, pass.getBytes(StandardCharsets.UTF_8));
            storedHash = new String(hash, StandardCharsets.UTF_8);
        }
        String sql = "INSERT INTO users(first_name,last_name,username,password_hash,phone_number,email) VALUES (?,?,?,?,?,?)";
        String petSql = "INSERT INTO patients(user_id,first_name) VALUES (?,?)";
        int id;

        try (Connection conn = DriverManager.getConnection(Database.dbUrl)) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, firstName);
                stmt.setString(2, lastName);
                stmt.setString(3, username);
                stmt.setString(4, storedHash);
                stmt.setString(5, phoneNumber);
                stmt.setString(6, email);
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("No user ID returned");
                    id = keys.getInt(1);
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(petSql)) {
                for (String pet : pets) {
                    stmt.setInt(1, id);
                    stmt.setString(2, pet);
                    stmt.executeUpdate();
                }
            }

            conn.commit();
        }

        Node node = (Node) actionEvent.getSource();
        while(node != null && !(node instanceof TabPane)){
            node = node.getParent();
        }


        if(node instanceof TabPane tabPane){
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vet/db/pages/tab.fxml"));
            Parent newTab = loader.load();

            ///Gets user using id previously used for petSql
            userTabController controller = loader.getController();
            controller.setUser(User.getUser(id));

            Tab tab = new Tab(firstName +" "+lastName,newTab);
            tabPane.getTabs().add(tab);

            Tab current = tabPane.getSelectionModel().getSelectedItem();
            tabPane.getTabs().remove(current);
            tabPane.getSelectionModel().select(tab);


        }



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
