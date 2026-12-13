module cl.duoc.playzone.playzone {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;

    opens cl.duoc.playzone to javafx.fxml;
    opens cl.duoc.playzone.controller to javafx.fxml;
    opens cl.duoc.playzone.model to javafx.base, javafx.fxml;

    exports cl.duoc.playzone;
    exports cl.duoc.playzone.controller;
    exports cl.duoc.playzone.model;
    exports cl.duoc.playzone.repository;
    exports cl.duoc.playzone.utils;
}