package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

/**
 * Interfaccia con metodi comuni a UmanoImpl e VirtualeImpl
 * ma con diverse implementazioni
 */
public interface GiocatoreService{
	
	/**
	 * 
	 * @param g
	 * @param tab
	 * @param gimpl
	 */
	public void mosseTurno(Giocatore g, TabelloneImpl tab, GiocoImpl gimpl);
	// ??? Parametro <T extends CasellaProprietà> ???
	
	/**
	 * 
	 * @param g
	 * @param costo
	 * @param gimpl
	 * @throws NoProprietàException
	 */
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException;
	 /**
	  * 
	  * @param g
	  * @param gimpl
	  * @throws NoProprietàException
	  */
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException;
	/**
	 * 
	 * @param mod
	 * @param mittente
	 * @param destinatario
	 * @param sProposta
	 * @param sRichiesta
	 * @param pProposta
	 * @param pRichiesta
	 * @param gimpl
	 */
	public void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl);
}
