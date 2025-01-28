package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta il gioco MonopoliUnivaq.
 * <p>
 * Questa classe gestisce lo stato del gioco, inclusi il tabellone, i giocatori
 * e il log del gioco.
 * </p>
 * <p>
 * La classe implementa {@link Serializable} per consentire la serializzazione
 * dello stato del gioco.
 * </p>
 * 
 * @see TabelloneSingleton
 * @see Giocatore
 * @serial
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class Gioco implements Serializable {
	
	/**
	 * Il tabellone di gioco.
	 */
	private TabelloneSingleton tabellone;
	
	/**
	 * La lista dei giocatori che partecipano alla partita.
	 */
	private List<Giocatore> giocatori;
	
	/**
	 * Il giocatore corrente, cioè colui che sta per effettuare il prossimo turno.
	 */
	private Giocatore gTurno;
	
	/**
	 * Il file di log in cui vengono registrate le azioni svolte durante il gioco.
	 */
	private File log;

	/**
	 * Costruisce un'istanza di Gioco inizializzando il tabellone, la lista di
	 * giocatori, il giocatore corrente e il file di log.
	 * 
	 */
	public Gioco() {
		tabellone = TabelloneSingleton.getIstanza();
		giocatori = new ArrayList<>();
		gTurno = null;
		log = new File("log.txt");
	}

	/**
	 * Restituisce il tabellone del gioco.
	 * 
	 * @return Il tabellone del gioco.
	 */
	public TabelloneSingleton getTabellone() {
		return tabellone;
	}

	/**
	 * Restituisce la lista dei giocatori.
	 * 
	 * @return La lista dei giocatori.
	 */
	public List<Giocatore> getGiocatori() {
		return giocatori;
	}

	/**
	 * Imposta la lista dei giocatori.
	 * 
	 * @param l La nuova lista dei giocatori.
	 */
	public void setGiocatori(List<Giocatore> l) {
		giocatori = l;
	}

	/**
	 * Restituisce il giocatore del turno attuale.
	 * 
	 * @return Il giocatore del turno attuale.
	 */
	public Giocatore getGTurno() {
		return gTurno;
	}

	/**
	 * Imposta il giocatore del turno attuale.
	 * 
	 * @param g Il giocatore del turno attuale.
	 */
	public void setGTurno(Giocatore g) {
		gTurno = g;
	}

	/**
	 * Restituisce il file di log del gioco.
	 * 
	 * @return Il file di log del gioco.
	 */
	public File getLog() {
		return log;
	}

	/**
	 * Restituisce una rappresentazione in formato stringa dello stato del gioco.
	 * <p>
	 * La stringa include le informazioni sui giocatori, le loro proprietà, stazioni
	 * e servizi, e lo stato attuale del tabellone.
	 * </p>
	 * 
	 * @return Una stringa contenete lo stato del gioco.
	 */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("\nStato del gioco: \n");		
		for (Giocatore elem : giocatori) {
			sb.append(elem + "\n");
		}
				
		sb.append("\n");
		return sb.toString();
	}

}
