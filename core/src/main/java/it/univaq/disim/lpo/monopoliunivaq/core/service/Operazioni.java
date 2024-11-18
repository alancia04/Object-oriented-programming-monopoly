package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * Interfaccia che definisce i metodi legati allo scambio di denaro.
 */
public interface Operazioni {
	
	/**
	 * Fa pagare una certa quantità di soldi al giocatore specificato.
	 * <p>
	 * Questo metodo sottrae una quantità di soldi dal saldo del giocatore
	 * indicato. Se il giocatore non possiede abbastanza soldi o non ha
	 * proprietà sufficienti per coprire il costo, viene lanciata un'eccezione
	 * {@link NoProprietàException}.
	 * </p>
	 * 
	 * @param g Il giocatore che deve effettuare il pagamento
	 * @param costo L'importo da pagare
	 * @param gimpl L'stanza di {@link GiocoImpl}
	 * @throws NoProprietàException Se il giocatore non ha proprietà
	 */
	public void paga(Giocatore g, int costo, boolean disdire, Gioco gioco) throws SoldiInsufficientiException;
	
	/**
	 * Fa incassare una certa quantità di soldi al giocatore specificato.
	 * <p>
	 * Questo metodo aggiunge una quantità di soldi al saldo del giocatore
	 * indicato.
	 * </p>
	 * @param g Il giocatore che deve incassare il denaro
	 * @param guadagno L'importo da incassare
	 */
	public void incassa(Giocatore g, int guadagno);

}
