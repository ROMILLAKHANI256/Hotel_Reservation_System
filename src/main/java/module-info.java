module com.fx.Hotel_Reservation_System {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;


    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires java.compiler;


    opens com.fx.Hotel_Reservation_System.controller to javafx.fxml,javafx.base;
    opens com.fx.Hotel_Reservation_System.models to javafx.fxml;

    opens com.fx.Hotel_Reservation_System to javafx.fxml, javafx.base;

    exports com.fx.Hotel_Reservation_System.controller to javafx.fxml;
    exports com.fx.Hotel_Reservation_System.models to javafx.fxml;
    exports com.fx.Hotel_Reservation_System;
}