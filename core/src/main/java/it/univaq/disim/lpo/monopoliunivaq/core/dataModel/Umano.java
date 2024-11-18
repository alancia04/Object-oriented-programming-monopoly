package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.PedineGiocatori;

/**
 * Rappresenta un giocatore umano nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Giocatore} e rappresenta un giocatore controllato direttamente
 * da un utente umano. Rispetto ai giocatori virtuali, le azioni di un giocatore umano
 * richiedono l'intervento diretto dell'utente per essere eseguite.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Umano extends Giocatore {
	
    /**
     * Costruttore di un giocatore umano.
     * 
     * @param n Nome del giocatore
     * @param v Indica se il giocatore è virtuale, false
     */
	public Umano(String n, boolean v, PedineGiocatori p) {
		super(n, v, p);
	}

}
