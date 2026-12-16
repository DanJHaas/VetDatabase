package vet.db;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import vet.db.pages.UIPage;
import vet.db.database.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class MainApp extends Application {

    public final static int appWidth = 960;
    public final static int appHeight = 540;
    private static Stage mainStage;
    private static final AppState appState = AppState.getInstance();

    public static Stage getStage() {
        return mainStage;
    }

    @Override
    public void start(Stage stage) {

        mainStage = stage;
        // example database query and update

//         populateDB();

        //TODO::1)Clean the db(take out unused items) (just ignore what we dont use)
        ///     2)Fix the date bug (likely in userTabController) (DONE)
        ///     3)Add refresh to repopulate the users (DONE)
        ///     4)When deleting an appointment should delete the Invoiced amount from total bill (DONE)
        ///     5)Tidy up some of the popup menus. (Its better)
        /// ****6)Add a viewable invoice page.***** (I added a Receipt)


        UIPage page = new UIPage("login");
        Scene sc = new Scene(page.getPage(), appWidth, appHeight);


        stage.setMinWidth(appWidth);
        stage.setMinHeight(appHeight);
        appState.switchPage(AppState.pageLogin);
        //stage.setScene(sc);
        //stage.show();

    }

    private void populateDB() {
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
        Patient.add(3, "max", "");
        Patient.add(5, "daisy", "");
        Patient.add(6, "rocky", "");

        Appointment.add(1, 1, "Annual checkup and rabies shot", new Date("11/12/2026").getTime());
        Appointment.add(1, 2, "Bandage change", new Date("11/12/2026").getTime());
        Appointment.add(2, 4, "Vaccination", new Date("11/12/2026").getTime());
        Appointment.add(2, 5, "Wound cleaning", new Date("11/12/2026").getTime());

        Invoice.add(1, 4, 1, 35.00);
        Invoice.add(1, 1, 4, 0.50);
        Invoice.add(2, 3, 1, 4.25);
        Invoice.add(2, 1, 2, 0.50);
        Invoice.add(3, 5, 1, 0.75);
        Invoice.add(4, 6, 2, 6.00);

        String billSql = """
        UPDATE users SET current_bill = current_bill + (
            SELECT COALESCE(SUM(i.item_cost * MAX(COALESCE(i.items_used, 1), 1)), 0)
            FROM invoices i
            JOIN appointments a ON a.appointment_id = i.appointment_id
            JOIN patients p ON p.patient_id = a.patient_id
            WHERE p.user_id = users.user_id)
        """;
        try (Connection conn = DriverManager.getConnection(Database.dbUrl);
             PreparedStatement stmt = conn.prepareStatement(billSql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}