package vet.db.pages;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import vet.db.AppState;
import vet.db.database.User;

/* This file is the controller for the Login page */

public class LoginController {
    private static final AppState appState = AppState.getInstance();
    public Label errorLabel;

    @FXML
    private TextField usernameTF;
    @FXML
    private PasswordField passwordTF;
    @FXML
    private Button submitButton;
    private final UIPage mainPage = new UIPage("main");



    @FXML
    private void loginSubmit() {
        String username = usernameTF.getText();
        String password = passwordTF.getText();
        boolean BYPASS_LOGIN = false;

        if((username.isBlank() || password.isBlank()) && !BYPASS_LOGIN) {
//            System.out.println("No username or password entered");
            errorLabel.setText("No username or password entered");
            return;
        }

        boolean shouldLogin = User.verifyPassword(username, password);

        if(shouldLogin || BYPASS_LOGIN) {
            
            appState.setUser(username);
            if(User.isEmployee(username)) {
                // load different scene if user is an employee
                System.out.printf("User %s is an employee%n", username);
                appState.setUser(username);
                appState.switchPage(AppState.pageEmployee);
            } else {
                appState.switchPage(AppState.pageUser);
            }


        } else {
            // display a text label below the login fields for user knowledge
            errorLabel.setText("INVALID USER OR PASS");

        }


    }

}
