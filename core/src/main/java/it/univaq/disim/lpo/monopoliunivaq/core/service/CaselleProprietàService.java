package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia implementata dalle caselle Proprietà, Stazioni e Servizi,
 * contiene i metodi comuni alle loro implementazioni, ma che sono
 * implemnetati diversamente
 */
public interface CaselleProprietàService {
	
	/**
	 * 
	 * @param g
	 * @param ti
	 * @return
	 */
	public boolean controllaGruppo(Giocatore g, TabelloneImpl ti);
	/**
	 * 
	 * @param g
	 */
	public void aggiornaPrezzo(Giocatore g);

}
