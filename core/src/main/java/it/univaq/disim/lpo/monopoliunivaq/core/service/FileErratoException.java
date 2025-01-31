package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Eccezione lanciata quando il file fornito non è valido o contiene errori.
 * <p>
 * Questa eccezione viene utilizzata quando non ci sono abbastanza righe 
 * in un file di testo rispetto a quelle richieste dal gioco, o non viene
 * trovato un file nella cartella resources. 
 * </p>
 * 
 * @serial
 */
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