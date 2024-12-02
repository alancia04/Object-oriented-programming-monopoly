package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * Interfaccia implementata da tutte le caselle del tabellone.
 */
@FunctionalInterface
public interface CasellaService<T extends Casella> {
	
	/**
	 * E' il metodo che svolge l'azione principale di una casella, quella
	 * che avviene appena un giocatore la raggiunge
	 * 
	 * @param g Giocatore che è arrivato sulla casella
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void azioni(T casella, Giocatore g, Gioco gioco);

}
