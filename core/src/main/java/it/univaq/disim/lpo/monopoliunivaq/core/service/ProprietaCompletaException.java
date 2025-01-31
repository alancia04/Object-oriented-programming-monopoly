package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione lanciata quando una proprietà è già completa 
 * e si cerca di costruire altre case. 
 * <p>
 * Questa eccezione viene lanciata quando un giocatore cerca di  
 * aumentare il numero di case in una proprietà che ha già raggiunto
 * il numero massimo.
 * </p>
 * 
 */
@SuppressWarnings("serial")
public class ProprietaCompletaException extends Exception {
	
	/**
	 * Costruttore per l'eccezione ProprietàCompletaException.
	 * 
	 * @param m Messaggio associato all'eccezione
	 */
	public ProprietaCompletaException(String m) {
		super(m);
	}

}
