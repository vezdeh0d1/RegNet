package de.sopro.model.entity;

import de.sopro.requests.FormularDTO;
import de.sopro.requests.ObjektDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "Trigger")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Trigger {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Boolean enabled;
	private Integer obereSchranke;
	private Integer untereSchranke;

	public Trigger(FormularDTO.TriggerDTO dto) {
		this.enabled = dto.enabled();
		this.obereSchranke = dto.auto_reject();
		this.untereSchranke = dto._notify();
	}

	public Trigger(ObjektDTO.TriggerDTO dto) {
		this.enabled = dto.enabled();
		this.obereSchranke = dto.auto_reject();
		this.untereSchranke = dto._notify();
	}

	//ct -1 wenn kleiner, 0 wenn gleich, 1 wenn größer
	public void useTriggerInt(Integer value) {
		if (!enabled || value == null) return;
		if (value.compareTo(obereSchranke) == 1 || value.compareTo(obereSchranke) == 0) {
			//implementierung direkte ablehnung
			//throw new RuntimeException("Objekt abgelehnt, Wert überschreitet obere Schranke:" + obereSchranke
			//);
			System.out.println("Objekt abgelehnt, Wert überschreitet obere Schranke:" + obereSchranke);
		} else if (value.compareTo(untereSchranke) == 1 || value.compareTo(untereSchranke) == 0) {
			//implementierung benachrichtigungstrigger
			//throw new RuntimeException("Notiz an Admin, Wert überschreitet untere Schranke:" + untereSchranke
			//);
			System.out.println("Notiz an Admin, Wert überschreitet untere Schranke:" + untereSchranke);
		}
	}

	public void useTriggerString(String stringValue) {
		if (!enabled || stringValue == null) return;

		int length = stringValue.length();
		if (obereSchranke < length) {
			//implementierung direkte ablehnung
			//throw new RuntimeException(
			//	"Objekt abgelehnt, Wert " + value + " überschreitet die obere Schranke"
			//);
			System.out.println("Objekt abgelehnt, Wert " + stringValue + " überschreitet die obere Schranke" );
		} 
		if (untereSchranke < length) {
			//implementierung benachrichtigungstrigger
			//throw new RuntimeException(
			//	"Notiz an Admin, Wert überschreitet die untere Schranke: " + untereSchranke
			//);
			System.out.println("Notiz an Admin, Wert überschreitet die untere Schranke: " + untereSchranke);
		}
	}
}