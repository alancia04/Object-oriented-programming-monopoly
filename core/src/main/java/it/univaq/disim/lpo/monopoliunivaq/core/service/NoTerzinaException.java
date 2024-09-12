package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione che viene lanciata se un giocatore non possiede terzine.
 * <p>
 * Una "terzina" si riferisce a un gruppo di tre proprietà dello stesso colore.
 * </p>
 * <p>
 * Questa eccezione viene lanciata quando un'operazione richiede che il giocatore 
 * abbia almeno una terzina e ciò non accade perché il giocatore ne è sprovvisto.
 * </p>
 * 
 */
@SuppressWarnings("serial")
public class NoTerzinaException extends Exception {
	
    /**
     * Costruttore della classe NoTerzinaException.
     * 
     * @param m Messaggio di errore associato all'eccezione
     */
	public NoTerzinaException(String m) {
		super(m);
	}

}
