package de.sopro.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class Admin extends Account{
    private String rolle = "ADMIN";

    private String OrganisationTyp;
    private String OrganisationName;
    private String Land;

    // Nur für JPA
    protected Admin() {}

    public Admin(String vorName, String nachName, String email, String passwort, String OrganisationName, String OrganisationTyp, String Land) {
        super(vorName, nachName , email, passwort);
        this.rolle = "ADMIN";
        this.OrganisationName = OrganisationName;
        this.OrganisationTyp = OrganisationTyp;
        this.Land = Land;
    }

    // Getter & Setter
    @Override
    public String getRole() {
        return "ADMIN"; // Spring Security nutzt das
    }
    
    public String getOrganisationName() { return OrganisationName; }
    public void setOrganisationName(String OrganisationName) { this.OrganisationName = OrganisationName; }

    public String getOrganisationTyp() { return OrganisationTyp; }
    public void setOrganisationTyp(String OrganisationTyp) { this.OrganisationTyp = OrganisationTyp; }

    public String getLand() { return Land; }
    public void setLand(String Land) { this.Land = Land; }
}
