package de.sopro.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "reporters")
public class Reporter extends Account {
    private String rolle = "REPORTER";

    // Nur für JPA
    protected Reporter() {}

    public Reporter(String vorName, String nachName,  String email, String passwort) {
        super(vorName, nachName, email, passwort);
        this.rolle = "REPORTER";
    }

    @Override
    public String getRole() {
        return "REPORTER"; // Spring Security nutzt das
    }
}
