package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * Interfaccia con i metodi legati allo scambio di soldi
 */
public interface Operazioni {
	
	/**
	 * Metodo che fa pagare al giocatore g una quantità di soldi costoSoldi
	 * @param gGiocatore che deve pagare
	 * @param costoSoldi da pagare
	 */
	public void paga(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException;
	/**
	 * Metodo che fa incassare al giocatore g una quantità di soldi costoSoldi
	 * @param gGiocatore che deve incassare
	 * @param costoSoldi da incassare
	 */
	public void incassa(Giocatore g, int guadagno);

}
