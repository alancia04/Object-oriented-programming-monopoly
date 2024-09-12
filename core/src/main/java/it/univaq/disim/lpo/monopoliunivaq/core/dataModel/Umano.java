package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Rappresenta un giocatore umano nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Giocatore} e rappresenta un giocatore controllato direttamente
 * da un utente umano. I giocatori umani prendono decisioni basate sulle loro preferenze e strategie.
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
	public Umano(String n, boolean v) {
		super(n,v);
	}

}
