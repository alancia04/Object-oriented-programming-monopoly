package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * Interfaccia che definisce i metodi comuni a UmanoImpl e VirtualeImpl,
 * ma con diverse implementazioni.
 * <p>
 * Questa interfaccia contiene i metodi utilizzati da entrambe le classi "UmanoImpl" e "VirtualeImpl",
 * con logiche di implementazione specifiche a seconda del tipo di giocatore.
 * </p>
 * 
 */
public interface GiocatoreService{
	
	/**
	 * Gestisce le mosse del turno del giocatore.
	 * <p>
	 * Questo metodo viene utilizzato per eseguire le azioni del giocatore nel corso del suo turno,
	 * come il lancio dei dadi e lo spostamento sul tabellone.
	 * </p>
	 * 
	 * @param g Giocatore che sta eseguendo il turno
	 * @param gimpl L'stanza di {@link GiocoImpl}
	 */
	public void mosseTurno(Giocatore g, GiocoImpl gimpl);
	// ??? Parametro <T extends CasellaProprietà> ???
	
	/**
	 * Gesisce la proposta di uno scambio di caselle Proprietà.
	 * <p>
	 * Questo metodo permette al giocatore di proporre uno scambio di casella Proprietà
	 * con un altro giocatore durante la partita.
	 * </p>
	 * 
	 * @param g Giocatore che sta proponendo lo scambio
	 * @param gimpl L'stanza di {@link GiocoImpl}
	 * @throws NoProprietàException Se il giocatore non ha caselle Proprietà da scambiare
	 */
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException; 
	
	/**
	 * Gestisce la vendita di una casella Proprietà.
	 * <p>
	 * Questo metodo permette al giocatore di vendere una proprietà per ottenere denaro.
	 * </p>
	 * 
	 * @param g Giocatore che sta vendendo una casella Proprietà
	 * @param costo Denaro ottenuto dalla vendita
	 * @param gimpl L'stanza di {@link GiocoImpl}
	 * @throws NoProprietàException Se il giocatore non ha caselle Proprietà da vendere
	 */
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException;
	
	/**
	 * Gestisce la risposta a una proposta di scambio.
	 * 
	 * @param <T>
	 * @param mod Modalità dello scambio
	 * @param mittente Giocatore che ha inviato la proposta di scambio
	 * @param destinatario Giocatore che ha ricevuto la proposta di scambio
	 * @param sProposta Somma di denaro proposta dal mittente
	 * @param sRichiesta Somma di denaro richiesto dal destinatario
	 * @param pProposta Proprietà richiesta dal mittente
	 * @param pRichiesta Proprietà richiesta dal destinatario
	 * @param gimpl L'stanza di {@link GiocoImpl}
	 */
	public <T extends CaselleProprietà> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, T pProposta, T pRichiesta, GiocoImpl gimpl);
}
