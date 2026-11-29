package vet.db.pages;

import javafx.fxml.Initializable;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import vet.db.AppState;

import java.net.URL;
import java.util.ResourceBundle;

public class UserController implements Initializable {
    private static final AppState appState = AppState.getInstance();


    // define fxids from SceneBuilder
    public ButtonBase btn1;
    public ButtonBase btn2;
    public ButtonBase logOutBtn;
    public Group rootGroup;
    public StackPane rootWindow;
    public VBox apt2;

    // example of adding entries to the expandable boxes
    // under the dropdown example tab
    // see buttons in the initialize() function below
    private TitledPane makePane() {
        TitledPane tp = new TitledPane();
        AnchorPane ap = new AnchorPane();
        Button btn = new Button("The Fun");

        ap.getChildren().add(btn);
        tp.setExpanded(false);
        tp.setFont(Font.font("Ariel", FontWeight.BOLD, 24.0));
        tp.setText("test");
        tp.setContent(ap);
        return tp;
    }



    // handles scaling the window
    private void updateScale() {
        // stretchy window, but looks good when maximized
        double w = rootGroup.getLayoutBounds().getWidth();
        double h = rootGroup.getLayoutBounds().getHeight();

        rootGroup.setScaleX(rootWindow.getWidth() / w);
        rootGroup.setScaleY(rootWindow.getHeight() / h);
    }

    /**
     * This is easier than defining a method for each button.
     * Objects that can use this method are:
     * {@link ButtonBase}, {@link ChoiceBox}, {@link ComboBoxBase},
     * {@link ContextMenu}, {@link MenuItem}, {@link TextField}
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        rootWindow.widthProperty().addListener((_, _, _) -> updateScale());
        rootWindow.heightProperty().addListener((_, _, _) -> updateScale());

        logOutBtn.setOnAction(_ -> appState.logout());

        btn1.setOnAction(_ -> {
            for (int i = 0; i < 20; i++) {
                apt2.getChildren().add(makePane());
            }
            System.out.println("Button1!");
        });

        btn2.setOnAction(_ -> {
            apt2.getChildren().add(makePane());
            System.out.println("Button2!");
        });
    }
}
