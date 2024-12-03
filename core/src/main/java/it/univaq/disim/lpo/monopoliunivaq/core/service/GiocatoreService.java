package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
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
public interface GiocatoreService {
	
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
	public void mosseTurno(Giocatore g, Gioco gioco);
	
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
	public void propostaScambio(Giocatore g, Gioco gioco) throws NoProprietaException; 
	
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
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException;
	
	/**
	 * Gestisce l'uscita del giocatore dalla prigione, ripristinando il suo stato
	 * 
	 * @param g
	 */
	public void esciPrigione (Giocatore g);
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * Il giocatore può uscire pagando una somma o lanciando i dadi
	 * 
	 * @param g Il giocatore che deve uscire dalla prigione
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @return true se il giocatore può uscire dalla prigione, false altrimenti
	 */
	public boolean controllaTurno(Giocatore g, Gioco gioco);
	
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
	public <E extends CasellaProprieta> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, E pProposta, E pRichiesta, Gioco gioco);
	
	public boolean controlloSoldi(Giocatore g, int costo);
	public List<Proprieta> getMyProprieta (Giocatore g);
	public List<Servizio> getMyServizi (Giocatore g);
	public List<Stazione> getMyStazioni (Giocatore g);
	public <T extends Casella> void bancarotta(Giocatore g, Gioco gioco);
	public <U extends CasellaProprieta> void risoluzioneScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, U pProposta, U pRichiesta, Gioco gioco);
	public void spostamento(Giocatore g, Gioco gioco);
	public <T extends CasellaProprieta> void conseguenzaAcquistoProprieta(Giocatore g, T proprietà, Gioco gioco);
	public <T extends CasellaProprieta> void aggiungiProprieta(Giocatore g, T proprietà, boolean aggiungi);
	
	public void paga(Giocatore g, int costo, boolean disdire, Gioco gioco) throws SoldiInsufficientiException;
	public void incassa(Giocatore g, int guadagno);
}
