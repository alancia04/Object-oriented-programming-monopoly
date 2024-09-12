package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;

/**
 * Interfaccia implementata dalle caselle Proprietà, Stazioni e Servizi.
 * <p>
 * Contiene i metodi comuni alle loro implementazioni, ma che sono
 * implemnetati diversamente.
 * </p>
 * 
 */
public interface CaselleProprietàService {
	
    /**
     * Aggiorna il prezzo associato alla casella specificata in base alle
     * azioni del giocatore.
     * 
     * @param g Il giocatore che interagisce con la casella
     * @param p La casella Proprietà, Stazione o Servizio da aggiornare
     * @param <T> Tipo di casella che estende CaselleProprietà
     */
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T p);

}
