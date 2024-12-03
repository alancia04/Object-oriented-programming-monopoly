package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;

/**
 * Interfaccia implementata dalle caselle Proprietà, Stazioni e Servizi.
 * <p>
 * Contiene i metodi comuni alle loro implementazioni, ma che sono
 * implemnetati diversamente.
 * </p>
 * 
 */
public interface CasellaProprietaService{
	
    /**
     * Aggiorna il prezzo associato alla casella specificata in base alle
     * azioni del giocatore.
     * 
     * @param g Il giocatore che interagisce con la casella
     * @param p La casella Proprietà, Stazione o Servizio da aggiornare
     * @param <T> Tipo di casella che estende CaselleProprietà
     */
	public <E extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, E p);

}
