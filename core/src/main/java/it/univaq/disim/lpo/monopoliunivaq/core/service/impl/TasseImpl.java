package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class TasseImpl implements CasellaService {

	/**
	 * 
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {
		int importoTassa = 100; // Importo della tassa
		GiocatoreImpl gi = new GiocatoreImpl();

		// Detrarre l'importo della tassa dal denaro del giocatore
		gi.paga(g, importoTassa, gimpl);
	}
}
