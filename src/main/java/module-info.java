module UrbanSignalementFX {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    opens application to javafx.fxml;
    opens model to javafx.base;
    opens controller to javafx.fxml;

    exports application;
    exports model;
    exports controller;
    exports service;
    exports util;
}

