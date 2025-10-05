package de.sopro.model.entity;

import de.sopro.requests.FormularDTO;
import de.sopro.requests.ObjektDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "textfeld")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Textfeld {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    private String name;

    private String inhalt;

	@OneToOne(cascade = CascadeType.ALL)
    private Trigger trigger;

	public Textfeld(FormularDTO.TextfeldDTO dto) {
		this.name = dto.feld_name();
		this.trigger = new Trigger(dto.trigger());
	}

    public Textfeld(ObjektDTO.TextfeldDTO dto) {
        this.name = dto.feld_name();
        this.trigger = new Trigger(dto.trigger());
        this.inhalt = dto.value();
    }
}