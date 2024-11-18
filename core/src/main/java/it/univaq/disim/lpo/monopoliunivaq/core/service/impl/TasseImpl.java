package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class TasseImpl implements CasellaService {

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Tasse"
	 * 
	 * @param g Il giocatore che si trova sulla tassa
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, Gioco gioco) {
		int importoTassa = 100; // Importo della tassa
		GiocatoreImpl gi = new GiocatoreImpl();
		
		System.out.println(String.format("\nIl giocatore %s è finito sulla tassa" , g.getNome()));
		// Detrarre l'importo della tassa dal denaro del giocatore
		try {
			gi.paga(g, importoTassa, false, gioco);
		} catch (SoldiInsufficientiException e) {}
	}
}
