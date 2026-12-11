package vet.db;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vet.db.pages.UIPage;
import vet.db.database.*;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class MainApp extends Application {

    private final static int appWidth = 960;
    private final static int appHeight = 540;
    private static Stage mainStage;
    private static final AppState appState = AppState.getInstance();

    public static int getAppHeight() {
        return appHeight;
    }

    public static int getAppWidth() {
        return appWidth;
    }
    public static Stage getStage() {
        return mainStage;
    }

    @Override
    public void start(Stage stage) {

        mainStage = stage;
        // example database query and update


        // when doing table joins then you can create a custom record for passing the data around
        List<Clinic> listOfThings = Database.query("SELECT * FROM clinics", Clinic::fromRow);

        for (Clinic clinic : listOfThings) {
            System.out.println(clinic.clinicId());
            System.out.println(clinic.name());
            System.out.println(clinic.address());
            System.out.println(clinic.phoneNumber());
        }

        System.out.println(new Date("11/12/2026").getTime());


//        String password = "Password1";
//        String password_wrong = "Password1";
//
//        byte[] hash = BCrypt.with(BCrypt.Version.VERSION_2Y).hash(12, password.getBytes(StandardCharsets.UTF_8));
//        String storedHash = new String(hash, StandardCharsets.UTF_8);
//        System.out.println(storedHash);
//
//        BCrypt.Result result = BCrypt.verifyer(BCrypt.Version.VERSION_2Y).verify(password_wrong.getBytes(StandardCharsets.UTF_8), storedHash.getBytes(StandardCharsets.UTF_8));
//        System.out.println(result.verified);


//        UIPage page = new UIPage("login");
//        Scene sc = new Scene(page.getPage(), appWidth, appHeight);
        /*
        * Need a class to hold program state Ex. AppState()
        * should ideally be a static class that is repopulated
        * on a new login
        *
        * Need to see how she wants us to handle Databases
        * before I can make a concrete proposal for state management
        *
        * AppState appState = new AppState()
        *
        * appState getters and setters
        *
        * maybe stores maps and arrays of data to populate
        * the MainPage controller states
        * */
        //TODO: make a dataclass that holds the overall state of the program

        UIPage page = new UIPage("login");
        Scene sc = new Scene(page.getPage(), appWidth, appHeight);


        stage.setMinWidth(appWidth);
        stage.setMinHeight(appHeight);
        appState.switchPage(AppState.pageLogin);
        //stage.setScene(sc);
        //stage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}