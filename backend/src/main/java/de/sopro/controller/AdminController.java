package de.sopro.controller;

import de.sopro.requests.FormularDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import de.sopro.FormularService;
import de.sopro.model.entity.Objekt;
import de.sopro.repository.ObjektRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;


@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private FormularService formularService;

    @Autowired
    private ObjektRepository objektRepo;


    @PostMapping("/formular")
    public ResponseEntity<String> addFormular(@RequestBody FormularDTO formular) {
        return formularService.createFormular(formular);
    }

    // Setzt global eines Objekts auf true (nur ADMIN)
    @PatchMapping("/objekte/{id}/global") //??????????????????????????????????????????????????????????????//
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> setObjektGlobal(@PathVariable Integer id) {
        Objekt obj = objektRepo.findById(id).orElse(null);
        if (obj == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Objekt nicht gefunden");
        }
        if (!obj.isGlobal()) {
            obj.setGlobal(true);
            objektRepo.save(obj);
            return ResponseEntity.ok("Objekt wurde auf global gesetzt");
        }
        return ResponseEntity.ok("Objekt ist bereits global"); 
    }


}