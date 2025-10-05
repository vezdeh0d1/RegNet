package de.sopro;

import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.sopro.model.entity.Admin;
import de.sopro.model.entity.User;
import de.sopro.model.entity.Reporter;

import de.sopro.model.entity.Objekt;

import de.sopro.model.entity.Formular;
//import de.sopro.model.entity.Formularmaske;
import de.sopro.model.entity.Textfeld;
import de.sopro.model.entity.Zahlenfeld;
import de.sopro.model.entity.Datumfeld;
import de.sopro.model.entity.Boolfeld;
import de.sopro.model.entity.Trigger;

import de.sopro.repository.AdminRepository;
import de.sopro.repository.ReporterRepository;
import de.sopro.repository.UserRepository;

import de.sopro.repository.ObjektRepository;

import de.sopro.repository.FormularRepository;
//import de.sopro.repository.FormularmaskeRepository;
import de.sopro.repository.TextfeldRepository;
import de.sopro.repository.ZahlenfeldRepository;
import de.sopro.repository.DatumfeldRepository;
import de.sopro.repository.ButtonRepository;
import de.sopro.repository.TriggerRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DemoDataConfig {

    @Bean
    CommandLineRunner loadDemoData(
        AdminRepository adminRepository,
        UserRepository userRepository, 
        ReporterRepository reporterRepository,

        ObjektRepository objektRepository,

        FormularRepository formularRepository,
        //FormularmaskeRepository formularmaskeRepository,
        TextfeldRepository textfeldRepository,
        ZahlenfeldRepository zahlenfeldRepository,
        DatumfeldRepository datumfeldRepository,
        ButtonRepository buttonRepository,
        TriggerRepository triggerRepository,

        PasswordEncoder passwordEncoder) {
        return args -> {
            if (adminRepository.count() == 0) { // nur einfügen, wenn DB leer
                Admin admin1 = new Admin(
                        "Max",
                        "Mustermann",
                        "admin1",
                        passwordEncoder.encode("admin1"),
                        "Register",
                        "IT",
                        "SH"
                );

                Admin admin2 = new Admin(
                        "Anna",
                        "Schmidt",
                        "admin2",
                        passwordEncoder.encode("admin2"),
                        "Regiser",
                        "IT",
                        "SH"
                );

                adminRepository.save(admin1);
                adminRepository.save(admin2);

                System.out.println(" Demo-Daten (Admin) erfolgreich geladen!");
            }
            if (userRepository.count() == 0) { // nur einfügen, wenn DB leer
                User user1 = new User(
                        "Markus",
                        "Mustermann",
                        "user1",
                        passwordEncoder.encode("user1"),
                        "Kiel"
                );

                User user2 = new User(
                        "Anna",
                        "Schmidt",
                        "user2",
                        passwordEncoder.encode("user2"),
                        "Rendsburg"
                );

                userRepository.save(user1);
                userRepository.save(user2);

                System.out.println(" Demo-Daten (User) erfolgreich geladen!");
            }

            if (reporterRepository.count() == 0) { // nur einfügen, wenn DB leer
                Reporter reporter = new Reporter(
                        "Markus",
                        "Mustermann",
                        "reporter",
                        passwordEncoder.encode("reporter")
                );


                reporterRepository.save(reporter);

                System.out.println(" Demo-Daten (Reporter) erfolgreich geladen!");
            }

            
             
            if(formularRepository.count() == 0){

               
// --------------------------HUND-----------------------------

/*
           String formularName1 = "Tierregistrierung – Hund";
            
            Formular formularHund = new Formular(formularName1, 1, null);
            Formularmaske maskeHund = new Formularmaske();

            
            formularHund.setFormularmaskes(maskeHund);
            maskeHund.setFormular(formularHund);

            
            String[][] textfelder1 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Rasse", "false", "", ""},
                {"Farbe", "false", "", ""},
                {"Mikrochip-Nummer", "false", "", ""},
                {"Besitzer: Name", "false", "", ""},
                {"Besitzer: Telefon", "false", "", ""},
                {"Besitzer: E-Mail", "false", "", ""},
                {"Kennzeichnungsnummer (Hundesteuer)", "false", "", ""}
            };

            for (String[] feld : textfelder1) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger); 
                t.setFormularmaske(maskeHund);
                maskeHund.addTextfeld(t);
            }

        
            String[][] zahlenfelder1 = {
                {"Gewicht (kg)", "false", "", "<=0"},
                {"Schulterhöhe (cm)", "false", "", "<10"}
            };

            for (String[] feld : zahlenfelder1) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeHund);
                maskeHund.addZahlenfeld(z);
            }
            String[][] datumfelder1 = {
                {"Geburtsdatum", "false", "", ""},
                {"Registriert am", "false", "", ""}
            };

            for (String[] feld : datumfelder1) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeHund);
                maskeHund.addDatumfeld(d);
            }
            String[][] boolfelder1 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""},
                {"Kastriert", "false", "", ""},
                {"Mikrochip vorhanden", "false", "", ""},
                {"Listenhund", "true", "ordnungsamt@stadt.de", ""}
            };

            for (String[] feld : boolfelder1) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeHund);
                maskeHund.addButton(b);
            }

            // speichern in die DB
            formularRepository.save(formularHund);
            formularmaskeRepository.save(maskeHund);

// -------------- KATZE ----------------------------------
            String formularName2 = "Tierregistrierung – Katze";
            Formular formularKatze = new Formular(formularName2, 1, null);
            Formularmaske maskeKatze = new Formularmaske();

            // Bidirektional verknüpfen
            formularKatze.setFormularmaskes(maskeKatze);
            maskeKatze.setFormular(formularKatze);

            // Textfelder
            String[][] textfelder2 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Rasse", "false", "", ""},
                {"Farbe", "false", "", ""},
                {"Mikrochip-Nummer", "false", "", ""},
                {"Besitzer: Name", "false", "", ""},
                {"Besitzer: Telefon", "false", "", ""},
                {"Besitzer: E-Mail", "false", "", ""}
            };

            for (String[] feld : textfelder2) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger);
                t.setFormularmaske(maskeKatze);
                maskeKatze.addTextfeld(t);
            }

            // Zahlenfelder
            String[][] zahlenfelder2 = {
                {"Gewicht (kg)", "false", "", "<=0"}
            };

            for (String[] feld : zahlenfelder2) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeKatze);
                maskeKatze.addZahlenfeld(z);
            }

            // Datumfelder
            String[][] datumfelder2 = {
                {"Geburtsdatum", "false", "", ""},
                {"Registriert am", "false", "", ""}
            };

            for (String[] feld : datumfelder2) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeKatze);
                maskeKatze.addDatumfeld(d);
            }

            // Boolean-Felder
            String[][] boolfelder2 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""},
                {"Kastriert", "false", "", ""},
                {"Mikrochip vorhanden", "false", "", ""},
                {"Freigänger", "false", "", ""}
            };

            for (String[] feld : boolfelder2) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeKatze);
                maskeKatze.addButton(b);
            }

            // Speichern
            formularRepository.save(formularKatze);
            formularmaskeRepository.save(maskeKatze);



            // -------------------------------------KANINCHEN--------------------------------------
            String formularName3 = "Tierregistrierung – Kaninchen";
            Formular formularKaninchen = new Formular(formularName3, 1, null);
            Formularmaske maskeKaninchen = new Formularmaske();
            formularKaninchen.setFormularmaskes(maskeKaninchen);
            maskeKaninchen.setFormular(formularKaninchen);

            // Textfelder
            String[][] textfelder3 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Rasse", "false", "", ""},
                {"Farbe", "false", "", ""}
            };
            for (String[] feld : textfelder3) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger);
                t.setFormularmaske(maskeKaninchen);
                maskeKaninchen.addTextfeld(t);
            }

            // Zahlenfelder
            String[][] zahlenfelder3 = {
                {"Gewicht (kg)", "false", "", "<=0"},
                {"Ohrenlänge (cm)", "false", "", "<1"}
            };
            for (String[] feld : zahlenfelder3) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeKaninchen);
                maskeKaninchen.addZahlenfeld(z);
            }

            // Datumfelder
            String[][] datumfelder3 = {
                {"Geburtsdatum", "false", "", ""}
            };
            for (String[] feld : datumfelder3) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeKaninchen);
                maskeKaninchen.addDatumfeld(d);
            }

            // Boolfelder
            String[][] boolfelder3 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""},
                {"Kastriert", "false", "", ""}
            };
            for (String[] feld : boolfelder3) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeKaninchen);
                maskeKaninchen.addButton(b);
            }
            formularRepository.save(formularKaninchen);
            formularmaskeRepository.save(maskeKaninchen);


            // --------------------------VOGEL-----------------------------------
            String formularName4 = "Tierregistrierung – Vogel";
            Formular formularVogel = new Formular(formularName4, 1, null);
            Formularmaske maskeVogel = new Formularmaske();
            formularVogel.setFormularmaskes(maskeVogel);
            maskeVogel.setFormular(formularVogel);

            // Textfelder
            String[][] textfelder4 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Art (z. B. Wellensittich)", "false", "", ""}
            };
            for (String[] feld : textfelder4) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger);
                t.setFormularmaske(maskeVogel);
                maskeVogel.addTextfeld(t);
            }

            // Zahlenfelder
            String[][] zahlenfelder4 = {
                {"Gewicht (kg)", "false", "", "<=0"},
                {"Flügelspannweite (cm)", "false", "", "<5"}
            };
            for (String[] feld : zahlenfelder4) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeVogel);
                maskeVogel.addZahlenfeld(z);
            }

            // Datumfelder
            String[][] datumfelder4 = {
                {"Geburtsdatum", "false", "", ""}
            };
            for (String[] feld : datumfelder4) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeVogel);
                maskeVogel.addDatumfeld(d);
            }

            // Boolfelder
            String[][] boolfelder4 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""},
                {"Mikrochip vorhanden", "false", "", ""}
            };
            for (String[] feld : boolfelder4) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeVogel);
                maskeVogel.addButton(b);
            }
            formularRepository.save(formularVogel);
            formularmaskeRepository.save(maskeVogel);


            // --------------------------REPTIL----------------------------------------------
            String formularName5 = "Tierregistrierung – Reptil";
            Formular formularReptil = new Formular(formularName5, 1, null);
            Formularmaske maskeReptil = new Formularmaske();
            formularReptil.setFormularmaskes(maskeReptil);
            maskeReptil.setFormular(formularReptil);

            // Textfelder
            String[][] textfelder5 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Art (z. B. Kornnatter)", "false", "", ""}
            };
            for (String[] feld : textfelder5) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger);
                t.setFormularmaske(maskeReptil);
                maskeReptil.addTextfeld(t);
            }

            // Zahlenfelder
            String[][] zahlenfelder5 = {
                {"Gewicht (kg)", "false", "", "<=0"},
                {"Länge (cm)", "false", "", "<5"}
            };
            for (String[] feld : zahlenfelder5) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeReptil);
                maskeReptil.addZahlenfeld(z);
            }

            // Datumfelder
            String[][] datumfelder5 = {
                {"Geburtsdatum", "false", "", ""}
            };
            for (String[] feld : datumfelder5) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeReptil);
                maskeReptil.addDatumfeld(d);
            }

            // Boolfelder
            String[][] boolfelder5 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""},
                {"Geschütztes Tier", "true", "naturschutz@stadt.de", ""}
            };
            for (String[] feld : boolfelder5) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeReptil);
                maskeReptil.addButton(b);
            }
            formularRepository.save(formularReptil);
            formularmaskeRepository.save(maskeReptil);


            //
            //--------------------- SONSTIGES------------------------------
            // 
            String formularName6 = "Tierregistrierung – Sonstiges";
            Formular formularSonstiges = new Formular(formularName6, 1, null);
            Formularmaske maskeSonstiges = new Formularmaske();
            formularSonstiges.setFormularmaskes(maskeSonstiges);
            maskeSonstiges.setFormular(formularSonstiges);

            // Textfelder
            String[][] textfelder6 = {
                {"Tierart", "false", "", ""},
                {"Name", "false", "", ""},
                {"Spezifizierung", "false", "", ""}
            };
            for (String[] feld : textfelder6) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Textfeld t = new Textfeld(feld[0], null, trigger);
                t.setFormularmaske(maskeSonstiges);
                maskeSonstiges.addTextfeld(t);
            }

            // Zahlenfelder
            String[][] zahlenfelder6 = {
                {"Gewicht (kg)", "false", "", "<=0"}
            };
            for (String[] feld : zahlenfelder6) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Zahlenfeld z = new Zahlenfeld(feld[0], null, trigger);
                z.setFormularmaske(maskeSonstiges);
                maskeSonstiges.addZahlenfeld(z);
            }

            // Datumfelder
            String[][] datumfelder6 = {
                {"Geburtsdatum", "false", "", ""}
            };
            for (String[] feld : datumfelder6) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Datumfeld d = new Datumfeld(feld[0], null, trigger);
                d.setFormularmaske(maskeSonstiges);
                maskeSonstiges.addDatumfeld(d);
            }

            // Boolfelder
            String[][] boolfelder6 = {
                {"Geimpft", "true", "tieramt@stadt.de", ""}
            };
            for (String[] feld : boolfelder6) {
                Trigger trigger = new Trigger(Boolean.parseBoolean(feld[1]), feld[2], feld[3]);
                Button b = new Button(feld[0], false, trigger);
                b.setFormularmaske(maskeSonstiges);
                maskeSonstiges.addButton(b);
            }
            formularRepository.save(formularSonstiges);
            formularmaskeRepository.save(maskeSonstiges);

            System.out.println("Demo-Daten (Formulare) erfolgreich geladen!");

            



            if (objektRepository.count() == 0) { // nur einfügen, wenn DB leer
                User user1 = userRepository.findByEmail("user1").orElse(null);
                User user2 = userRepository.findByEmail("user2").orElse(null);
                Date datum1 = java.sql.Date.valueOf("2025-09-20");
                Date datum2 = java.sql.Date.valueOf("2025-09-21");
                Formular formular1 = formularRepository.findById(1).orElseThrow();
                Formular formular2 = formularRepository.findById(2).orElseThrow();
               
                String json1 = "{\"formular_id\":\"8366549881789260\",\"formular_name\":\"Tierregistrierung – Hund\",\"textfelder\":[{\"feld_id\":\"6305029781843878\",\"feld_name\":\"Tierart\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Hund\"},{\"feld_id\":\"8025204739135481\",\"feld_name\":\"Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Bello\"},{\"feld_id\":\"7744712955549363\",\"feld_name\":\"Rasse\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Labrador Retriever\"},{\"feld_id\":\"7209014035881972\",\"feld_name\":\"Farbe\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Schwarz\"},{\"feld_id\":\"5372142938054591\",\"feld_name\":\"Mikrochip-Nummer\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"DE-123-456-789\"},{\"feld_id\":\"2108799558212680\",\"feld_name\":\"Besitzer: Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Max Mustermann\"},{\"feld_id\":\"5839105532464531\",\"feld_name\":\"Besitzer: Telefon\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"+49 151 23456789\"},{\"feld_id\":\"2348959682872177\",\"feld_name\":\"Besitzer: E-Mail\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"max@example.com\"},{\"feld_id\":\"1994312108762235\",\"feld_name\":\"Kennzeichnungsnummer (Hundesteuer)\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"HST-2025-001\"}],\"zahlfelder\":[{\"feld_id\":\"0557271908071081\",\"feld_name\":\"Gewicht (kg)\",\"type\":\"int\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"<=0\"},\"value\":28},{\"feld_id\":\"2293618201354054\",\"feld_name\":\"Schulterhöhe (cm)\",\"type\":\"int\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"<10\"},\"value\":56}],\"datumfelder\":[{\"feld_id\":\"2326119809870340\",\"feld_name\":\"Geburtsdatum\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2020-03-14\"},{\"feld_id\":\"9033788232071066\",\"feld_name\":\"Registriert am\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2025-09-20\"}],\"boolfelder\":[{\"feld_id\":\"9312017809926857\",\"feld_name\":\"Geimpft\",\"type\":\"boolean\",\"trigger\":{\"enabled\":true,\"notify\":\"tieramt@stadt.de\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"8608538734636061\",\"feld_name\":\"Kastriert\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"0747544383976402\",\"feld_name\":\"Mikrochip vorhanden\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"6428903399225338\",\"feld_name\":\"Listenhund\",\"type\":\"boolean\",\"trigger\":{\"enabled\":true,\"notify\":\"ordnungsamt@stadt.de\",\"autoReject\":\"\"},\"value\":false}]}";
                            
                String json2 = "{\"formular_id\":\"1322212409368355\",\"formular_name\":\"Tierregistrierung – Katze\",\"textfelder\":[{\"feld_id\":\"9792517871154132\",\"feld_name\":\"Tierart\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Katze\"},{\"feld_id\":\"0212881167769251\",\"feld_name\":\"Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Minka\"},{\"feld_id\":\"4515561816264128\",\"feld_name\":\"Rasse\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Europäisch Kurzhaar\"},{\"feld_id\":\"9344327009987069\",\"feld_name\":\"Farbe\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Getigert\"},{\"feld_id\":\"2952613293436365\",\"feld_name\":\"Mikrochip-Nummer\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"DE-987-654-321\"},{\"feld_id\":\"1972398244767174\",\"feld_name\":\"Besitzer: Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Anna Müller\"},{\"feld_id\":\"0708321465538549\",\"feld_name\":\"Besitzer: Telefon\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"+49 171 99887766\"},{\"feld_id\":\"4775168237353577\",\"feld_name\":\"Besitzer: E-Mail\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"anna@example.com\"}],\"zahlfelder\":[{\"feld_id\":\"0613126512165189\",\"feld_name\":\"Gewicht (kg)\",\"type\":\"int\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"<=0\"},\"value\":4}],\"datumfelder\":[{\"feld_id\":\"2147887043778922\",\"feld_name\":\"Geburtsdatum\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2022-05-02\"},{\"feld_id\":\"9714850047807720\",\"feld_name\":\"Registriert am\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2025-09-21\"}],\"boolfelder\":[{\"feld_id\":\"8106057757062711\",\"feld_name\":\"Geimpft\",\"type\":\"boolean\",\"trigger\":{\"enabled\":true,\"notify\":\"tieramt@stadt.de\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"8382765519020788\",\"feld_name\":\"Kastriert\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":false},{\"feld_id\":\"5942592624721124\",\"feld_name\":\"Mikrochip vorhanden\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"1534543833192172\",\"feld_name\":\"Freigänger\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true}]}";

                String json1_revision_inhalt = "{\"formular_id\":\"8366549881789260\",\"formular_name\":\"Tierregistrierung – Hund\",\"textfelder\":[{\"feld_id\":\"6305029781843878\",\"feld_name\":\"Tierart\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Hund\"},{\"feld_id\":\"8025204739135481\",\"feld_name\":\"Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Bello\"},{\"feld_id\":\"7744712955549363\",\"feld_name\":\"Rasse\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Pudel\"},{\"feld_id\":\"7209014035881972\",\"feld_name\":\"Farbe\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Pink\"},{\"feld_id\":\"5372142938054591\",\"feld_name\":\"Mikrochip-Nummer\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"DE-123-456-789\"},{\"feld_id\":\"2108799558212680\",\"feld_name\":\"Besitzer: Name\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"Marie Grevenbroich\"},{\"feld_id\":\"5839105532464531\",\"feld_name\":\"Besitzer: Telefon\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"+49 151 23456789\"},{\"feld_id\":\"2348959682872177\",\"feld_name\":\"Besitzer: E-Mail\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"max@example.com\"},{\"feld_id\":\"1994312108762235\",\"feld_name\":\"Kennzeichnungsnummer (Hundesteuer)\",\"type\":\"string\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"HST-2025-001\"}],\"zahlfelder\":[{\"feld_id\":\"0557271908071081\",\"feld_name\":\"Gewicht (kg)\",\"type\":\"int\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"<=0\"},\"value\":28},{\"feld_id\":\"2293618201354054\",\"feld_name\":\"Schulterhöhe (cm)\",\"type\":\"int\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"<10\"},\"value\":56}],\"datumfelder\":[{\"feld_id\":\"2326119809870340\",\"feld_name\":\"Geburtsdatum\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2020-03-14\"},{\"feld_id\":\"9033788232071066\",\"feld_name\":\"Registriert am\",\"type\":\"date\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":\"2025-09-20\"}],\"boolfelder\":[{\"feld_id\":\"9312017809926857\",\"feld_name\":\"Geimpft\",\"type\":\"boolean\",\"trigger\":{\"enabled\":true,\"notify\":\"tieramt@stadt.de\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"8608538734636061\",\"feld_name\":\"Kastriert\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"0747544383976402\",\"feld_name\":\"Mikrochip vorhanden\",\"type\":\"boolean\",\"trigger\":{\"enabled\":false,\"notify\":\"\",\"autoReject\":\"\"},\"value\":true},{\"feld_id\":\"6428903399225338\",\"feld_name\":\"Listenhund\",\"type\":\"boolean\",\"trigger\":{\"enabled\":true,\"notify\":\"ordnungsamt@stadt.de\",\"autoReject\":\"\"},\"value\":false}]}";


                Objekt obj1 = new Objekt(
                    false,
                    user1,
                    false,
                    json1, 
                    null,  
                    datum1,
                    formular1
                );

                Objekt obj2 = new Objekt(
                    true,
                    user2,
                    false,
                    json2,
                    null,  
                    datum1,
                    formular2
                );

                Objekt revision = new Objekt(
                    false,
                    user1,
                    false,
                    json1_revision_inhalt
                );

                revision.setRevision(obj1);

                objektRepository.save(obj1);
                objektRepository.save(obj2);
                objektRepository.save(revision);

                System.out.println(" Demo-Daten (Objekte) erfolgreich geladen!");
            }*/

            
            }   
        };
        }
}
