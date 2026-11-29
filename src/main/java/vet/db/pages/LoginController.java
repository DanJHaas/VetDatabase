package vet.db.pages;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;

import javafx.scene.control.TextField;
import vet.db.MainApp;
import vet.db.database.User;

/* This file is the controller for the Login page */

public class LoginController {
    @FXML
    private TextField username;
    @FXML
    private TextField password;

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
        boolean BYPASS_LOGIN = false;

        if((username.getText().isBlank() || password.getText().isBlank()) && !BYPASS_LOGIN) {
            System.out.println("No username or password entered");
            return;
        }

        boolean shouldLogin = User.verifyPassword(username.getText(), password.getText());

        if(shouldLogin || BYPASS_LOGIN) {

            if(User.isEmployee(username.getText())) {
                // load different scene if user is an employee
                System.out.println(String.format("User %s is an employee", username.getText()));
            }

            MainApp.getStage().setScene(new Scene(mainPage.getPage()));
            MainApp.getStage().show();

        } else {
            // display a text label below the login fields for user knowledge
            System.out.println("WRONG PASSWORD OR USERNAME");
        }


    }

}
