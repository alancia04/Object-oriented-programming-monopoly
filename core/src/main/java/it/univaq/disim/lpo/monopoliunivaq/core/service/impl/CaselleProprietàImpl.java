package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

/**
 * Classe di implementazione per la gestione delle caselle Proprietà.
 * <p>
 * Questa classe fornisce un metodo per determinare il tipo di casella Proprietà
 * in base al nome della casella.
 * </p>
 * 
 */
public class CaselleProprietàImpl{
   
	/**
	 * Restituisce il tipo di casella Proprietà in base al nome della casella.
	 * <p>
	 * Questo metodo controlla se il nome corrisponde a una stazione, servizio
     * o proprietà.
     * </p>
     * 
	 * @param nome Il nome della casella
	 * @return Il tipo di casella Proprietà corrispondente ai valori di {@link ListaCaselleProprietà}
	 */
	public static ListaCaselleProprietà getTipoProprietà (String nome) {
		
		for(ListaStazioni ls : ListaStazioni.values())
			if((ls.name()).equals(nome))
				return ListaCaselleProprietà.STAZIONE;
		
		for(ListaServizi ls : ListaServizi.values())
			if((ls.name()).equals(nome))
				return ListaCaselleProprietà.SERVIZIO;
		
		// Altrimenti è una proprietà
		return ListaCaselleProprietà.PROPRIETà;
		
	}
	
}
