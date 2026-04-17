module com.medimanager {
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.zxing;
    requires com.google.zxing.javase;
    requires org.slf4j.simple;
    requires java.desktop;

    opens com.medimanager to javafx.graphics, javafx.fxml;
    opens com.medimanager.controller to javafx.fxml;

    exports com.medimanager;
}
