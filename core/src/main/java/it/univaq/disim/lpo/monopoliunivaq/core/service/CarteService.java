package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia implementata dalle sotto-classi di Carte.
 */
@FunctionalInterface
public interface CarteService{
	
	/**
	 * Metodo per la creazione del mazzo di carte
	 * 
	 * @param ti Implementazione del Tabellone
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void creaMazzo(TabelloneImpl ti, GiocoImpl gimpl);

}
