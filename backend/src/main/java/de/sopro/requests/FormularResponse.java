package de.sopro.requests;

import de.sopro.model.entity.Formular;
import de.sopro.model.entity.Trigger;

import java.util.List;

public record FormularResponse(
		int formular_id,
		String formular_name,
		List<TriggerFeldResponse> textfelder,
		List<TriggerFeldResponse> zahlfelder,
		List<FeldResponse> datumfelder,
		List<FeldResponse> boolfelder
) {

	public record FeldResponse(
			int feld_id,
			String feld_name
	) {}

	public record TriggerFeldResponse(
			int feld_id,
			String feld_name,
			TriggerResponse trigger
	) {

		TriggerFeldResponse(int feld_id, String feld_name, Trigger trigger) {
			this(feld_id, feld_name, new TriggerResponse(trigger));
		}

	}

	public record TriggerResponse(
			int trigger_id,
			boolean enabled,
			int lower_bound,
			int upper_bound
	) {

		public TriggerResponse(Trigger trigger) {
			this(trigger.getId(), trigger.getEnabled(), trigger.getUntereSchranke(), trigger.getObereSchranke());
		}

	}

	public FormularResponse(Formular formular) {
		this(
				formular.getFormularID(),
				formular.getName(),
				formular.getTextfelder().stream().map((feld) -> new TriggerFeldResponse(feld.getId(), feld.getName(), feld.getTrigger())).toList(),
				formular.getZahlenfelder().stream().map((feld) -> new TriggerFeldResponse(feld.getId(), feld.getName(), feld.getTrigger())).toList(),
				formular.getDatumfelder().stream().map((feld) -> new FeldResponse(feld.getId(), feld.getName())).toList(),
				formular.getBoolfelder().stream().map((feld) -> new FeldResponse(feld.getId(), feld.getName())).toList()
		);
	}

}