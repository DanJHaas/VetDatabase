package vet.db.pages;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import vet.db.AppState;
import vet.db.database.Database;
import vet.db.database.User;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class EmployeeController implements Initializable {
    private static final AppState appState = AppState.getInstance();
    public Button logOutBtn;
    public VBox apt2;
    public ListView<User> clientList;
    public TabPane tabPane;
    public Button createNewUser;
    ObservableList<User> users = FXCollections.observableArrayList();


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadClients();

    }

    public void loadClients(){
        String sql = """
        SELECT u.*
        FROM users u
        WHERE NOT EXISTS (SELECT 1 FROM employees e WHERE e.user_id = u.user_id)
        ORDER BY u.last_name, u.first_name
        """;
        //get clients
        try(Connection conn = DriverManager.getConnection(Database.dbUrl);
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                users.add(User.fromRow(rs));
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        clientList.setItems(users);
        clientList.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty){
                super.updateItem(user,empty);
                setText(empty || user == null ? null : user.firstName() + " " + user.lastName());
            }

        });
        clientList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                User selected = clientList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    try {
                        openUserTab(selected);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

    }

    public void logOut(ActionEvent actionEvent) {
        appState.logout();
    }
    public void openUserTab(User selected) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vet/db/pages/tab.fxml"));
        Parent newTab = loader.load();

        userTabController controller = loader.getController();
        controller.setUser(selected);

        Tab tab = new Tab(selected.firstName() + " " + selected.lastName(), newTab);
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
    }

    public void createNewUser(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vet/db/pages/new-user.fxml"));

        Tab tab = new Tab("New User",loader.load());
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
    }

    public void refresh(ActionEvent actionEvent) {
        users.clear();
        loadClients();
    }
}

