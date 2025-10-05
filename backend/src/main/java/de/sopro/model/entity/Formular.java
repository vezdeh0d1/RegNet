package de.sopro.model.entity;


import de.sopro.requests.FormularDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Formular")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Formular {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer formularID;

	private String name;

	@OneToMany(cascade = CascadeType.ALL)
	private List<Textfeld> textfelder = new ArrayList<>();

	@OneToMany(cascade = CascadeType.ALL)
	private List<Zahlenfeld> zahlenfelder = new ArrayList<>();

	@OneToMany(cascade = CascadeType.ALL)
	private List<Datumfeld> datumfelder = new ArrayList<>();

	@OneToMany(cascade = CascadeType.ALL)
	private List<Boolfeld> boolfelder = new ArrayList<>();

	public Formular(FormularDTO dto) {
		this.name = dto.formular_name();
		this.textfelder = dto.textfelder().stream().map(Textfeld::new).toList();
		this.zahlenfelder = dto.zahlfelder().stream().map(Zahlenfeld::new).toList();
		this.datumfelder = dto.datumfelder().stream().map(Datumfeld::new).toList();
		this.boolfelder = dto.boolfelder().stream().map(Boolfeld::new).toList();
	} 
}