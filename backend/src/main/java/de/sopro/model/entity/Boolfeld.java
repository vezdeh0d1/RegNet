package de.sopro.model.entity;

import de.sopro.requests.FormularDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "boolfeld")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Boolfeld {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String name;

	public Boolfeld(FormularDTO.BoolfeldDTO dto) {
		this.name = dto.feld_name();
	}

}