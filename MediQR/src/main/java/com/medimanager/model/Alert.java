package com.medimanager.model;

public class Alert {

    private final String code;
    private final AlertSeverity severity;
    private final String message;

    public Alert(String code, AlertSeverity severity, String message) {
        this.code = code;
        this.severity = severity;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "[" + severity + "] " + message;
    }
}
