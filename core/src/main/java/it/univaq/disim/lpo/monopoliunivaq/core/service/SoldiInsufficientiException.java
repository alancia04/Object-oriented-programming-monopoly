package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione lanciata quando un giocatore non ha fondi sufficienti per completare un'operazione.
 * <p>
 * Questa eccezione viene utilizzata per segnalare situazioni in cui il saldo del giocatore
 * non è sufficiente per pagare costi come acquisti, tasse o affitti.
 * </p>
 * 
 */
@SuppressWarnings("serial")
public class SoldiInsufficientiException extends Exception {
	
    /**
     * Costruttore della classe SoldiInsufficientiException.
     * 
     * @param m Messaggio di errore associato all'eccezione.
     */
	public SoldiInsufficientiException(String m) {
		super(m);
	}
	
}
