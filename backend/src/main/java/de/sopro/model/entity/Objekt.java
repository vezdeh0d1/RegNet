package de.sopro.model.entity;

import java.sql.Date;
import jakarta.persistence.*;



@Entity
@Table(name = "Objekt")
public class Objekt {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
	private Integer objektID;

    @ManyToOne
    private Formular formular;

    private Date erstellDatum;

    @ManyToOne
    @JoinColumn(name = "account_ID")
    private Account account;

    // für die Inhalte des Objektes
    @Column(length = 10000)
    private String inhalt;

    private boolean global = false;

    private boolean freigabe = false;

    @OneToOne
    @JoinColumn(name = "revision_id")
    private Objekt revision;

    public Objekt() {}
    //Date, revision rausgenommen, Account freigabe reingepackt
    //public Objekt(Objekt revision, boolean global, String inhalt, Date erstellDatum) {
    public Objekt(boolean global, Account account, boolean freigabe, String inhalt) {
        this.global = global;
        this.inhalt = inhalt;
        this.account = account;
        this.freigabe = freigabe;
        //Bei neuen Objekten gibt es noch keine ältere Version
        this.revision = null;
        //this.erstellDatum = erstellDatum;
    }
    
    //Nur für DemoDataConfig
    public Objekt(boolean global, Account account, boolean freigabe, String inhalt, Objekt revision, Date erstellDatum, Formular formular ) {
        this.global = global;
        this.inhalt = inhalt;
        this.account = account;
        this.freigabe = freigabe;
        this.revision = revision;
        this.erstellDatum = erstellDatum;
        this.formular = formular;
    }


    //Getter
    public Integer getObjektID() {
        return objektID;
    }

    public Date getErstellDatum() {
        return erstellDatum;
    }

    public String getInhalt() {
        return inhalt;
    }

    public boolean isGlobal() {
        return global;
    }

    public Objekt getRevision() {
        return revision;
    }

    public Account getAccount() {
        return account;
    }



    //Setter
    public void setErstellDatum(Date erstellDatum) {
        this.erstellDatum = erstellDatum;
    }

    public void setInhalt(String inhalt) {
        this.inhalt = inhalt;
    }

    public void setGlobal(boolean global) {
        this.global = global;
    }

    public void setRevision(Objekt revision) {
        this.revision = revision;
    }

    public void setAccount(Account account) {
        this.account = account;
    }
    public void setObjektID(Integer objektID) {
        this.objektID = objektID;
    }
}