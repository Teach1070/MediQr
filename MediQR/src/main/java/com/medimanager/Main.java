package com.medimanager;

import javafx.application.Application;

/**
 * Launcher entry point used for IDE/classpath execution.
 *
 * Running a JavaFX Application subclass directly often fails from IDE
 * classpath launches. This wrapper delegates to MainApp cleanly.
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
