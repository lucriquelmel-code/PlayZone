module cl.duoc.playzone.playzone {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens cl.duoc.playzone to javafx.fxml;
    exports cl.duoc.playzone;
}