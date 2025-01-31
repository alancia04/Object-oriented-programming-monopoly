package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Tassa;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione del servizio per la casella "Tassa" nel gioco.
 * 
 */
public class TassaImpl implements CasellaService<Tassa> {

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Tasse".
	 * Il giocatore deve pagare un ammontare pari alla costante {@link IMPORTO_TASSA}. 
	 * 
	 * @param g 	Il giocatore che si trova sulla tassa.
	 * @param gioco L'istanza del gioco corrente.
	 */
	@Override
	public void azioni(Tassa t, Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		
		System.out.println(String.format("\nIl giocatore %s è finito sulla tassa" , g.getNome()));
		TerminaleSingleton.longSleep();
		
		// Detrarre l'importo della tassa dal denaro del giocatore
		try {
			gi.paga(g, TabelloneSingleton.IMPORTO_TASSA, false, gioco);
		} catch (SoldiInsufficientiException e) {}
	}
}
