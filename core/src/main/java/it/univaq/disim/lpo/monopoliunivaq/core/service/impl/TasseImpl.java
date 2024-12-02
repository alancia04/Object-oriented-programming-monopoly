package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Tasse;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class TasseImpl implements CasellaService<Tasse> {

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Tasse"
	 * 
	 * @param g Il giocatore che si trova sulla tassa
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Tasse t, Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		
		System.out.println(String.format("\nIl giocatore %s è finito sulla tassa" , g.getNome()));
		// Detrarre l'importo della tassa dal denaro del giocatore
		try {
			gi.paga(g, TabelloneSingleton.IMPORTO_TASSA, false, gioco);
		} catch (SoldiInsufficientiException e) {}
	}
}
