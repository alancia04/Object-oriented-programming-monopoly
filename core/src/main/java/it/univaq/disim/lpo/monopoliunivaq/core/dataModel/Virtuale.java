package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.PedineGiocatori;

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
     * @param n Nome del giocatore
     * @param v Indica se il giocatore è virtuale, true
     */
	public Virtuale(String n, boolean v, PedineGiocatori p) {
		super(n, v, p);
	}

}
