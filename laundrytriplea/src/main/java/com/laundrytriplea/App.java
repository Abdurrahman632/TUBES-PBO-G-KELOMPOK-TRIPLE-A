package com.laundrytriplea;

import java.net.URL;

import com.laundrytriplea.models.DatabaseConnection;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Tes Koneksi Database saat awal buka
            DatabaseConnection db = new DatabaseConnection();
            System.out.println("Database Initialization Success.");

            // Load Login FXML
            URL fxmlLocation = getClass().getResource("/fxml/auth/Login.fxml"); 
            if (fxmlLocation == null) { 
                throw new RuntimeException("FXML file not found"); 
            } 
 
            FXMLLoader loader = new FXMLLoader(fxmlLocation); 
            Scene scene = new Scene(loader.load()); 

            // Load CSS
            URL cssLocation = getClass().getResource("/css/style.css");
            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            }

            primaryStage.setTitle("Laundry Triple A - Login");
            primaryStage.setScene(scene);
            
            // Setting agar aplikasi Full Screen / Maximized
            primaryStage.setMaximized(true); 
            
            primaryStage.show();

            // [MATERI: ANONYMOUS CLASS / LAMBDA]
            // Menangani event saat aplikasi ditutup (tanda silang diklik)
            primaryStage.setOnCloseRequest(e -> {
                db.close();
                System.out.println("Aplikasi ditutup, koneksi DB diputus.");
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}