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
    public final static int appWidth = 960;
    public final static int appHeight = 540;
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


        // example database query and update
        Database.tryParseSchema("schema.sql");
        Clinic.add("pet central", "312 makeitup ave", "111-555-5555");
        Clinic.add("care palace", "342 parade st", "222-555-5555");

        //userid 1
        User.add(1, "alex", "hirsh", "a.hir", "test123", "111-555-5555", "a.hir@gmail.com", 100.0);
        User.add(1, "john", "walmart", "j.wal", "test456", "222-555-5555", "j.wal@gmail.com", 150.0);
        User.add(1, "james", "johnson", "j.john", "test789", "333-555-5555", "j.john@gmail.com", 0.0);
        User.add(1, "brandon", "french", "b.fr", "test101", "444-555-5555", "b.fr@gmail.com", 10.0);
        User.add(2, "maria", "santos", "m.san", "test112", "555-555-5555", "m.san@gmail.com", 75.0);
        User.add(2, "david", "chen", "d.chen", "test131", "666-555-5555", "d.chen@gmail.com", 220.5);
        User.add(2, "sarah", "miller", "s.mil", "test415", "777-555-5555", "s.mil@gmail.com", 50.0);
        User.add(2, "kevin", "okafor", "k.oka", "test161", "888-555-5555", "k.oka@gmail.com", 5.0);
        //userid 8

        //alex hirsh
        Employee.add(1, "future");

        //maria santos
        Employee.add(5, "future");

        Item.add(1, "Gauze", 0.50, 20);
        Item.add(1, "Disposable Gloves", 12.50, 40);
        Item.add(1, "Bandage Roll", 4.25, 75);
        Item.add(1, "Rabies Vaccine", 35.00, 20);
        Item.add(2, "Syringe", 0.75, 200);
        Item.add(2, "Antiseptic Wipes", 6.00, 100);

        Patient.add(1, "biscuit", "");
        Patient.add(2, "luna", "");
        Patient.add(2,"wulfen","");
        Patient.add(3, "max", "");
        Patient.add(5, "daisy", "");
        Patient.add(6, "rocky", "");

        Appointment.add(1, 1, "Annual checkup and rabies shot", new Date("11/12/2026").getTime());
        Appointment.add(1, 2, "Bandage change", new Date("11/12/2026").getTime());
        Appointment.add(1, 2, "Bandage and stiches removal", new Date("11/12/2026").getTime());
        Appointment.add(1, 2, "Check Up", new Date("11/12/2026").getTime());
        Appointment.add(1, 3, "Check Up", new Date("11/12/2026").getTime());
        Appointment.add(2, 4, "Vaccination", new Date("11/12/2026").getTime());
        Appointment.add(2, 5, "Wound cleaning", new Date("11/12/2026").getTime());

        Invoice.add(1, 4, 1, 35.00);
        Invoice.add(1, 1, 4, 0.50);
        Invoice.add(2, 3, 1, 4.25);
        Invoice.add(2, 1, 2, 0.50);
        Invoice.add(3, 5, 1, 0.75);
        Invoice.add(4, 6, 2, 6.00);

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
//        stage.setScene(sc);
//        stage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}