package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * Interfaccia implementata da tutte le caselle del tabellone.
 */
@FunctionalInterface
public interface CasellaService {
	
	/**
	 * E' il metodo che svolge l'azione principale di una casella, quella
	 * che avviene appena un giocatore la raggiunge
	 * 
	 * @param g Giocatore che è arrivato sulla casella
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void azioni(Giocatore g, Gioco gioco);

}
