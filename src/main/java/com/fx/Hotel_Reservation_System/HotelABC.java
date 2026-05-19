
package com.fx.Hotel_Reservation_System;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HotelABC extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HotelABC.class.getResource("mainbooking.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Hotel ABC");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}