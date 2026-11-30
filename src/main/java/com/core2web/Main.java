package com.core2web;
import com.core2web.view.SplachScreen;
import javafx.application.Application;  
public class Main {
    public static void main(String[] args) {
        System.out.println("Starting HerHealth Application...");
        try {
            Class.forName("com.core2web.config.FirebaseConfig");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Application.launch(SplachScreen.class, args);
    }
}
