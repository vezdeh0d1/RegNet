package de.sopro.model.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User extends Account {
    private String rolle = "USER";

    private String adresse;

    //Nur für JPA
    protected User() {
    }


    public User(String vorName, String nachName,  String email, String passwort, String adresse) {
        super(vorName, nachName,  email, passwort);
        this.rolle = "USER";
        this.adresse =adresse;
    }

    @Override
    public String getRole() {
        return "USER"; // Spring Security nutzt das
    }

    
    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
}
