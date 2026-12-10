package vet.db.pages;

import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import vet.db.AppState;

import java.net.URL;
import java.util.ResourceBundle;

public class EmployeeController implements Initializable {
    private static final AppState appState = AppState.getInstance();
    public Button logOutBtn;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }



    public void logOut(ActionEvent actionEvent) {
        appState.logout();
    }
}
