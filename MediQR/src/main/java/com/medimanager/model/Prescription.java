package com.medimanager.model;

import java.time.LocalDateTime;

/**
 * Represents a prescription header stored in the database.
 */
public class Prescription {

    private Integer id;
    private String number;
    private String patientSsn;
    private String doctorRpps;
    private LocalDateTime issueDate;
    private LocalDateTime expirationDate;
    private PrescriptionStatus status;
    private String globalComment;
    private String qrCodeData;

    public Prescription() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getPatientSsn() {
        return patientSsn;
    }

    public void setPatientSsn(String patientSsn) {
        this.patientSsn = patientSsn;
    }

    public String getDoctorRpps() {
        return doctorRpps;
    }

    public void setDoctorRpps(String doctorRpps) {
        this.doctorRpps = doctorRpps;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }

    public String getGlobalComment() {
        return globalComment;
    }

    public void setGlobalComment(String globalComment) {
        this.globalComment = globalComment;
    }

    public String getQrCodeData() {
        return qrCodeData;
    }

    public void setQrCodeData(String qrCodeData) {
        this.qrCodeData = qrCodeData;
    }
}
