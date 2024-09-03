package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;

/**
 * Interfaccia implementata dalle caselle Proprietà, Stazioni e Servizi,
 * contiene i metodi comuni alle loro implementazioni, ma che sono
 * implemnetati diversamente
 */
public interface CaselleProprietàService {
	/**
	 * 
	 * @param g
	 */
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T p);

}
