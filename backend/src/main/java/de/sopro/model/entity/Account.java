package de.sopro.model.entity;

import jakarta.persistence.*;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "BenutzerAccount")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Account implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer accountID;
    private String vorName;
    private String nachName;

    private String email;
    private String passwort;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<Objekt> objekte = new ArrayList<>();

    //Nur für JPA
    protected Account() {
    }

    public Account(String vorName, String nachName, String email, String passwort) {
        this.vorName = vorName;
        this.nachName = nachName;
        this.email = email;
        this.passwort = passwort;
    }

    //Getter


    public Integer getAccountID() { return accountID; }

    public String getVorName() {
        return vorName;
    }
    public String getNachName() {
        return nachName;
    }
    
    public String getEmail() {
        return email;
    }
    public String getPasswort() {
        return passwort;
    }



    //Setter
    public void setVorName(String vorName) {this.vorName = vorName;}
    public void setNachName(String nachName) { this.nachName = nachName;}
    public void setEmail(String email) { this.email = email;}
    public void setPasswort(String passwort) { this.passwort = passwort;}
    public void setAccountID(Integer accountID) { this.accountID = accountID; }


    @Override
    public String getPassword() { return this.passwort; }

    @Override
    public String getUsername() { return this.email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    // Authority aus der Rolle der Subklasse erzeugen
    return List.of(new SimpleGrantedAuthority("ROLE_" + getRole()));
}

    @Override
    public boolean isEnabled() { return true; }

    // Jede Subklasse liefert ihre Rolle zurück
    public abstract String getRole();

}
