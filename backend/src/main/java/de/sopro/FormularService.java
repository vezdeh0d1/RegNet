package de.sopro;

import de.sopro.model.entity.Formular;
import de.sopro.repository.FormularRepository;
import de.sopro.requests.FormularDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class FormularService {

	private final FormularRepository formularRepo;


	/// Alle aktuell gespeicherten Formulare als Liste wiedergeben
	public List<Formular> getAlleFormulare() {
		var list = new ArrayList<Formular>();
		formularRepo.findAll().forEach(list::add);
		return list;
	}


	/// Formular anhand von Namen suchen
	public Formular getFormularByName(String name) {
		return formularRepo.findByName(name)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formular nicht gefunden"));
	}


	/// Formular anhand von Id suchen
	public Formular getFormularById(int id) {
		return formularRepo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formular nicht gefunden"));
	}

	/// Ein neues Formular anlegen (nur für Admins)
	@Transactional
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> createFormular(@Valid FormularDTO dto) {

		if (dto == null)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Keine Daten übermittelt");

		// Neue Maske anlegen (ID von DB, NICHT aus DTO)
		var formular = formularRepo.save(new Formular(dto));
		System.out.println(formular);
		return ResponseEntity.ok("Formular erfolgreich erstellt");
	}
}