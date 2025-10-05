package de.sopro.model.entity;

import de.sopro.requests.FormularDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "datumfeld")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Datumfeld {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String name;

	public Datumfeld(FormularDTO.DatumfeldDTO dto) {
		this.name = dto.feld_name();
	}

}