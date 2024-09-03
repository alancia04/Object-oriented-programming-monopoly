package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia con metodi comuni a UmanoImpl e VirtualeImpl
 * ma con diversa implementazione
 */
public interface GiocatoreService{
	
	/**
	 * Mosse che il giocatore di turno può effettuare dopo essersi spostato
	 * sul tabellone
	 * @param gGiocatore di turno
	 * @param tabImplementazione del Tabellone
	 */
	public void mosseTurno(Giocatore g, TabelloneImpl tab, GiocoImpl gimpl);
	// ??? Parametro <T extends CasellaProprietà> ???
	
	/**
	 * Se il giocatore non ha abbastanza soldi per pagare (costo), dovrà vendere 
	 * una delle sue proprietà finché non avrà abbastanza soldi; se non riuscirà
	 * comunque a pagare perché non ha abbastanza proprietà, il giocatore
	 * andrà in bancarotta
	 * @param gGiocatore di turno
	 * @param costoSoldi da pagare
	 */
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException;
	 /** 
	 * @param g
	 */
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException;
	/**
	 * 
	 * @param g
	 */
	public void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl);
}
