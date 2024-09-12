package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Rappresenta un giocatore virtuale nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Giocatore} e rappresenta un giocatore controllato automaticamente
 * dal sistema piuttosto che da un utente umano. I giocatori virtuali prendono decisioni
 * in base a logiche predefinite anziché azioni dirette dell'utente.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Virtuale extends Giocatore {
	
    /**
     * Costruttore di un giocatore virtuale.
     * 
     * @param n Nome del giocatore
     * @param v Indica se il giocatore è virtuale, true
     */
	public Virtuale(String n, boolean v) {
		super(n,v);
	}

}
