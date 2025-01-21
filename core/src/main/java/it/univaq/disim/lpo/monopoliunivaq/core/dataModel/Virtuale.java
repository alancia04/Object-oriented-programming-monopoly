package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta un giocatore virtuale nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Giocatore} e rappresenta un giocatore controllato automaticamente
 * dal sistema. I giocatori virtuali prendono decisioni
 * in base a logiche predefinite.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Virtuale extends Giocatore {
	
    /**
     * Costruttore di un giocatore virtuale.
     * 
     * @param n Il nome del giocatore.
     * @param v Indica se il giocatore è virtuale, true.
     * @param p La pedina del giocatore
     */
	public Virtuale(String n, boolean v, ListaPedineGiocatori p) {
		super(n, v, p);
	}

}
