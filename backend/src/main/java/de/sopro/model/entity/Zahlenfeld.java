package de.sopro.model.entity;

import de.sopro.requests.FormularDTO;
import de.sopro.requests.ObjektDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "zahlenfeld")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Zahlenfeld {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String name;

	private Integer inthalt;

	@OneToOne(cascade = CascadeType.ALL)
	private Trigger trigger;

	//für eigene Verwendung
	public Zahlenfeld(FormularDTO.ZahlfeldDTO dto) {
		this.name = dto.feld_name();
		this.trigger = new Trigger(dto.trigger());
	}

	public Zahlenfeld(ObjektDTO.ZahlenfeldDTO dto) {
		this.name = dto.feld_name();
		this.trigger = new Trigger(dto.trigger());
		this.inthalt = dto.value();
	}

}