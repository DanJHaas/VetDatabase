package vet.db.pages;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import javafx.scene.control.TextField;
import vet.db.AppState;
import vet.db.database.User;

/* This file is the controller for the Login page */

public class LoginController {
    private static final AppState appState = AppState.getInstance();

    @FXML
    private TextField usernameTF;
    @FXML
    private TextField passwordTF;
    @FXML
    private Button submitButton;
    private final UIPage mainPage = new UIPage("main");

    /* ON entering a correct password and username it switches the loader to the main page.
       Can and will make this better, is just a proof of concept until we have users and such.
       The way it parses and gets information is clunky but it does work
       TODO::I did put a users table in the db to test this so we will have to drop that
     */

    @FXML
    private void loginSubmit() {
        String username = usernameTF.getText();
        String password = passwordTF.getText();
        boolean BYPASS_LOGIN = true;

        if((username.isBlank() || password.isBlank()) && !BYPASS_LOGIN) {
            System.out.println("No username or password entered");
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
            System.out.println("WRONG PASSWORD OR USERNAME");
        }


    }

}
