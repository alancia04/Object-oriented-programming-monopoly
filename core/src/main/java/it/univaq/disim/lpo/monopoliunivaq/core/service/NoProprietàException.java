package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione che viene lanciata se un giocatore non ha più caselle Proprietà.
 * <p>
 * Questa eccezione viene lanciata quando un'operazione richiede che
 * un giocatore abbia almeno una casella Proprietà e ciò non accade perché 
 * il giocatore ne è sprovvisto.
 * </p>
 * 
 */
@SuppressWarnings("serial")
public class NoProprietàException extends Exception {
	
	/**
     * Costruttore della classe NoProprietàException.
     * 
     * @param m Messaggio di errore associato all'eccezione
     */
	public NoProprietàException(String m) {
		super(m);
	}
}
