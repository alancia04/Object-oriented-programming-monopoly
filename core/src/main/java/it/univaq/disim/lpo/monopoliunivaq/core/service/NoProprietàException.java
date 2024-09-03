package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione che viene lanciata se un giocatore non ha più proprietà
 */
@SuppressWarnings("serial")
public class NoProprietàException extends Exception {
	
	public NoProprietàException(String m) {
		messaggio=m;
	}

}
