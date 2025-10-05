package de.sopro.requests;

import java.util.List;

public record ObjektDTO(
		String formular_name,
		List<ObjektDTO.TextfeldDTO> textfelder,
		List<ObjektDTO.ZahlenfeldDTO> zahlfelder,
		List<ObjektDTO.DatumfeldDTO> datumfelder,
		List<ObjektDTO.BoolfeldDTO> boolfelder
) {

    public record TextfeldDTO( String feld_name, TriggerDTO trigger, String value) {}

    public record ZahlenfeldDTO( String feld_name, TriggerDTO trigger, Integer value) {}

    public record DatumfeldDTO( String feld_name, String value) {}

    public record BoolfeldDTO( String feld_name, Boolean value) {}

	public record TriggerDTO(boolean enabled, int _notify, int auto_reject) {}
}