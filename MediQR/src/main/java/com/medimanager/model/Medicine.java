package com.medimanager.model;

/**
 * Minimal medicine model used by the prescription form.
 */
public class Medicine {

    private Integer id;
    private String name;
    private String form;
    private String dosage;
    private boolean active;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDisplayName() {
        StringBuilder builder = new StringBuilder(name == null ? "" : name);
        if (form != null && !form.isBlank()) {
            builder.append(" - ").append(form);
        }
        if (dosage != null && !dosage.isBlank()) {
            builder.append(" ").append(dosage);
        }
        return builder.toString().trim();
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
