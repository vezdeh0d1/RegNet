package de.sopro.controller;

import de.sopro.FormularService;
import de.sopro.model.JsonUtil;
import de.sopro.requests.FormularDTO;
import de.sopro.requests.FormularResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/formulare")
@RequiredArgsConstructor
public class FormularController {

	private final FormularService formularService;

	@GetMapping("/all")
	public ResponseEntity<List<FormularResponse>> getAlleFormulare() {
		return ResponseEntity.ok(formularService.getAlleFormulare()
				.stream()
				.map(FormularResponse::new)
				.toList());
	}

	@GetMapping("/get/{id}")
	public ResponseEntity<FormularResponse> getFormularById(@PathVariable Integer id) {
		return ResponseEntity.ok(new FormularResponse(formularService.getFormularById(id)));
	}

	@GetMapping("/find/{name}")
	public ResponseEntity<FormularResponse> getFormularByName(@PathVariable String name) {
		return ResponseEntity.ok(new FormularResponse(formularService.getFormularByName(name)));
	}

	@PostMapping(value = "/create", consumes = "application/json")
	public ResponseEntity<String> addFormular(@RequestBody FormularDTO formular) {
		formularService.createFormular(formular);
		return ResponseEntity.ok(JsonUtil.toJson(formular)); /// TODO: Change response code to 201 "created"
	}

}