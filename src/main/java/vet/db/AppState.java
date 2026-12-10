package vet.db;

import javafx.scene.Scene;
import vet.db.pages.UIPage;

public class AppState {

    private static AppState instance = null;
    public static final UIPage pageLogin = new UIPage("login");
    public static final UIPage pageUser = new UIPage("user");
    public static final UIPage pageEmployee = new UIPage("employee");


    private String username;
    private UIPage currentPage;



    private AppState() {
        username = null;
        currentPage = pageLogin;
    }


    public void switchPage(UIPage page) {
        MainApp.getStage().setScene(new Scene(page.getPage()));
        MainApp.getStage().show();
        currentPage = page;
    }

    public String getUser(){return username;}
    public void setUser(String username) {
        this.username = username;
    }

    public void logout() {
        username = null;
        switchPage(pageLogin);
    }



    public static AppState getInstance() {
        if(instance == null) {
            instance = new AppState();
        }

        return instance;
    }
}
