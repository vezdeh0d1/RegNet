package de.sopro.requests;

import java.util.List;

public record FormularDTO(
		String formular_name,
		List<TextfeldDTO> textfelder,
		List<ZahlfeldDTO> zahlfelder,
		List<DatumfeldDTO> datumfelder,
		List<BoolfeldDTO> boolfelder
) {

	public record TextfeldDTO(String feld_name, TriggerDTO trigger) {}

	public record ZahlfeldDTO(String feld_name, TriggerDTO trigger) {}

	public record DatumfeldDTO(String feld_name) {}

	public record BoolfeldDTO(String feld_name) {}

	public record TriggerDTO(boolean enabled, int _notify, int auto_reject) {}
}