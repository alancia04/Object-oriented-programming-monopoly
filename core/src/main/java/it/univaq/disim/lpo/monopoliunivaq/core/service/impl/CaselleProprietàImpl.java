package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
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
public abstract class CaselleProprietàImpl {

	/**
	 * Restituisce il tipo di casella Proprietà in base al nome della casella.
	 * <p>
	 * Questo metodo controlla se il nome corrisponde a una stazione, servizio o
	 * proprietà.
	 * </p>
	 * 
	 * @param nome Il nome della casella
	 * @return Il tipo di casella Proprietà corrispondente ai valori di
	 *         {@link ListaCaselleProprietà}
	 */
	public static ListaCaselleProprietà getTipoProprietà(CaselleProprietà cp) {

		for (ListaStazioni ls : ListaStazioni.values())
			if (ls.equals(cp.getValEnum()))
				return ListaCaselleProprietà.STAZIONE;
		for (ListaServizi ls : ListaServizi.values())
			if (ls.equals(cp.getValEnum()))
				return ListaCaselleProprietà.SERVIZIO;
		// Altrimenti è una Proprietà
		return ListaCaselleProprietà.PROPRIETà;

	}

	public <T extends CaselleProprietà> Giocatore trovaProprietario(T proprietà, GiocoImpl gimpl) {
		for (Giocatore giocatore : gimpl.getGioco().getGiocatori()) {
			if (giocatore.getMyProprietà().contains(proprietà) || giocatore.getMyStazioni().contains(proprietà)
					|| giocatore.getMyServizi().contains(proprietà)) {
				return giocatore; // Restituisce il proprietario della proprietà
			}
		}
		return null; // Se nessun giocatore possiede la proprietà
	}

}
