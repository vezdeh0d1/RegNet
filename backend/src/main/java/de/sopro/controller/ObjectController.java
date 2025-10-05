package de.sopro.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Text;

import de.sopro.model.entity.Account;
import de.sopro.model.entity.Datumfeld;
import de.sopro.model.entity.Objekt;
import de.sopro.model.entity.Textfeld;
import de.sopro.model.entity.Trigger;
import de.sopro.model.entity.Zahlenfeld;
import de.sopro.repository.AccountRepository;
import de.sopro.repository.ObjektRepository;
import de.sopro.requests.FormularDTO.TriggerDTO;
import de.sopro.requests.*;
import jakarta.annotation.Resource;
import de.sopro.model.JsonUtil;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;


 
@RestController
@RequestMapping("/api")
public class ObjectController {

    private final ObjektRepository objektRepository;
    private final AccountRepository accountRepository;

    @Autowired
    public ObjectController(ObjektRepository objektRepository, AccountRepository accountRepository){
        this.objektRepository = objektRepository;
        this.accountRepository = accountRepository;
    }
    

    //Gibt alle Objekte zurück, die bestimmter Benutzer sehen kann
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/objects/{userID}")
    public ResponseEntity<String> showObjectsToUser(@PathVariable int userID) {

        Account acc = accountRepository.findByAccountID(userID);
        List<Objekt> user_obj = objektRepository.findByAccount(acc);
        List<Objekt> glob_obj = objektRepository.findByGlobal(true);

        if (user_obj.isEmpty() && glob_obj.isEmpty()) {
            return ResponseEntity.ok("User sieht keine Objekte");
        }

        List<String> obj_inhalte = new ArrayList<>();

        //Inhalt von den obj bekommen
        if(!user_obj.isEmpty()) {
            for(Objekt obj : user_obj) {
                if (obj.getInhalt() != null && obj.getRevision() == null){
                    obj_inhalte.add(obj.getInhalt());
                }
            }
        }
        if(!glob_obj.isEmpty()){
            for(Objekt obj : glob_obj) {
                if (obj.getInhalt() != null){
                    obj_inhalte.add(obj.getInhalt());
                }
            }
        }
        
        String objects = JsonUtil.toJson(obj_inhalte);
        
        return ResponseEntity.ok(objects);
           
    }


    //gibt ein bestimmtes Objekt zurück, das zu id gehört
    @GetMapping("/object/{objectId}")
    public ResponseEntity<String> showObject(@PathVariable int objectId) {
    
        Objekt obj = objektRepository.findById(objectId).orElse(null);
        
        if (obj != null) {
            String obj_inhalt = obj.getInhalt();
            return ResponseEntity.ok(obj_inhalt);
        }else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body("Objekt nicht vorhanden");
        }
    }

    
    //gibt Liste aller Objekte zurück
    @PreAuthorize("hasAnyRole('REPORTER', 'ADMIN')")
    @GetMapping("/objects")
    public ResponseEntity<String> showAllObjects() {

        List<Objekt> objekte = objektRepository.findAll();
        if (objekte.isEmpty()) {
            return ResponseEntity.ok("Keine Objekte in DB");
        }

        List<String> obj_inhalte = new ArrayList<>();

        //Inhalt von den obj bekommen
        for(Objekt obj : objekte) {
            if (obj.getInhalt() != null){
                obj_inhalte.add(obj.getInhalt());
            }

        }

        String json_obj = JsonUtil.toJson(obj_inhalte);

        return ResponseEntity.ok(json_obj);
    }

    //Erstelle neues Objekt (ausgefülltes Formular)
    @PreAuthorize("hasRole('USER')")
    @PostMapping(value = "/object", consumes = "application/json")
    public String addObject(@RequestBody ObjektDTO ausgefülltesFormular) {

        //Finde den User, der das Objekt erstellt hat
        Account user = accountRepository.findByAccountID(3);
        if (user == null) {
            return "Benutzer nicht vorhanden";
        }

        //Prüfe Trigger für Zahlen- und Textfelder
        for (var f : ausgefülltesFormular.zahlfelder()) {
            Trigger triggerEntity = new Trigger(f.trigger()); // DTO -> Entity
            triggerEntity.useTriggerInt(f.value());
        }

        for (var f : ausgefülltesFormular.textfelder()) {
            Trigger triggerEntity = new Trigger(f.trigger()); // DTO -> Entity
            triggerEntity.useTriggerString(f.value());
        }

        //erstelle neues Objekt mit den Werten
        Objekt neuesObjekt = new Objekt(false, user, false, ausgefülltesFormular.toString());
        objektRepository.save(neuesObjekt);

        return "Added Objekt mit ID " + neuesObjekt.getObjektID() + " to Database ";
    }



    //Packt neues Objekt in DB, macht aus altem Objekt Revision, erwartet im json_inhalt alle Attribute (nicht nur die, die geändert wurden)
    @PutMapping("object/{userID}/{objectID}")
    public ResponseEntity<String> updateObject(@PathVariable int userID, @PathVariable int objectID, @RequestBody String json_inhalt) {
        Objekt old_obj = objektRepository.findById(objectID).orElse(null);

        if (old_obj == null) {
             return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body("Object " + objectID + " doesn't exist");
        }

        int accID_of_object_creator = old_obj.getAccount().getAccountID();

        if(accID_of_object_creator != userID) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body("Wrong User");
        }
        
        //Neues Objekt mit geupdatetem Inhalt aber sonst gleich zu altem Objekt
        Objekt new_obj = new Objekt();
        new_obj.setErstellDatum(old_obj.getErstellDatum());
        new_obj.setGlobal(old_obj.isGlobal());
        new_obj.setAccount(accountRepository.findByAccountID(userID));
        new_obj.setInhalt(json_inhalt);

        //Abgesprochen war: Die Revisionen sind verlinkt: ältestes-> älteres -> aktuelles -> null
        
        old_obj.setRevision(new_obj);
        objektRepository.save(new_obj);

        
        
        return ResponseEntity.ok("Object " + old_obj.getObjektID() + " successfully changed to " + new_obj.getObjektID());
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("object/revision/{objectID}")
    public ResponseEntity<String> getRevisionForObject(@PathVariable int objectID) {
        List<Objekt> all_revisions = new ArrayList<>();
        Objekt obj = objektRepository.findById(objectID).orElse(null);

        if(obj == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body("Object " + objectID + " does not exist");
        }

        //Die neueste Version hat im Revisionsfeld = null, eine vorangehende Version hat revision = neue_version
        Objekt revision = objektRepository.findByRevision(obj).orElse(null);
        //revision wird null, wenn nach einer revision zu einem Objekt_1 gesucht wird, zu der kein Objekt in Spalte revision = Objekt_1 stehen hat
        //Version1.revision = Version2; Version2.revision = Version3; Version3.revision = null; Älteste Version 1 hat also kein Objekt in DB mit revision = Version1
        while(revision != null ) {
            Objekt old_version = revision;
            all_revisions.add(old_version);
            revision = objektRepository.findByRevision(old_version).orElse(null);

        }

        if(all_revisions.isEmpty()) {
            return ResponseEntity.ok("Object " + objectID + " has no revisions");
        }

        List<String> revisionen_inhalte = new ArrayList<>();
        for(Objekt rev: all_revisions) {
            revisionen_inhalte.add(rev.getInhalt());
        }


        String all_revisions_json = JsonUtil.toJson(revisionen_inhalte);
        return ResponseEntity.ok(all_revisions_json);
    }

    
    
    

}
