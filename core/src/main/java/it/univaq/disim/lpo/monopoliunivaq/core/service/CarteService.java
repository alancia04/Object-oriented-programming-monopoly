package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia implementata dalle sotto-classi di Carte
 */
@FunctionalInterface
public interface CarteService{
	
	/**
	 * Metodo per la creazione del mazzo di carte
	 * @param tiImplementazione del Tabellone
	 */
	public void creaMazzo(TabelloneImpl ti, Gioco partita);

}
