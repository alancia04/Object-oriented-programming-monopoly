package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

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
     * @param n Il nome del giocatore.
     * @param v Indica se il giocatore è virtuale, false.
     * @param p La pedina del giocatore
     */
	public Umano(String n, boolean v, ListaPedineGiocatori p) {
		super(n, v, p);
	}

}
