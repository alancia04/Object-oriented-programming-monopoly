package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;

/**
 * Interfaccia implementata dalle caselle Proprietà, Stazioni e Servizi.
 * <p>
 * Fornisce metodi comuni alle loro implementazioni, che vengono personalizzati
 * a seconda del tipo specifico di casella.
 * </p>
 */
public interface CasellaProprietaService{
	
	 /**
     * Aggiorna il prezzo associato alla casella specificata in base alle
     * azioni del giocatore.
     * <p>
     * Questo metodo è utilizzato per modificare il prezzo di una casella di tipo 
     * Proprietà, Stazione o Servizio, in base all'interazione del giocatore.
     * </p>
     * 
     * @param g Il giocatore che sta interagendo con la casella.
     * @param p La casella Proprietà, Stazione o Servizio da aggiornare.
     * @param <E> Tipo di casella che estende {@link CasellaProprieta}.
     */
	public <E extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, E p);

}
