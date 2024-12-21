package it.univaq.disim.lpo.monopoliunivaq.core.service;

@SuppressWarnings("serial")
public class FileErratoException extends Exception {
	
	/**
	 * Costruttore per l'eccezione FileErratoException.
	 * 
	 * @param m Messaggio associato all'eccezione
	 */
	public FileErratoException(String m) {
		super(m);
	}

}