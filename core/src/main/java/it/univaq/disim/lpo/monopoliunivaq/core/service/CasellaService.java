package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia implementata da tutte le caselle del tabellone
 */
@FunctionalInterface
public interface CasellaService {
	
	/**
	 * E' il metodo che svolge l'azione principale di una casella, quella
	 * che avviene appena un giocatore la raggiunge
	 * @param gGiocatore che è arrivato sulla casella
	 * @param ti
	 */
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl);

}
