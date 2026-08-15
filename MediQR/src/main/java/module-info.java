module com.medimanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.logging;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires com.google.zxing;
    requires com.google.zxing.javase;

    exports com.medimanager;
    exports com.medimanager.dto;
    exports com.medimanager.model;

    opens com.medimanager.controller to javafx.fxml;
}
atte