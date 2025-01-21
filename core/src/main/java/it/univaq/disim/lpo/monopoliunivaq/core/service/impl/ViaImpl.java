package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class ViaImpl implements CasellaService<Via>{

	/**
	 * Verifica se il giocatore di turno è passato per il Via, se ciò
	 * è accaduto, il giocatore incassa 200$
	 * 
	 * @param via	L'istanza della classe
	 * @param g		Il giocatore che bisogna verificare se ha superato il via
	 * @param gioco	L'istanza del gioco corrente
	 */
	@Override
	public void azioni(Via via, Giocatore g, Gioco gioco) {
		if (via.getPosizioneArrivo() < via.getPosizionePartenza()) {
			System.out.println(String.format("\n%s ha superato il Via!", g.getNome()));
			TerminaleSingleton.shortSleep();
			GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
			gi.incassa(g, 200);
		}

	}

}
