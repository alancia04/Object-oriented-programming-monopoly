package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta il gioco MonopoliUnivaq.
 * <p>
 * Questa classe gestisce lo stato del gioco, inclusi il tabellone, i giocatori e il log del gioco.
 * </p>
 * <p>
 * La classe implementa {@link Serializable} per consentire la serializzazione dello stato del gioco.
 * </p>
 * 
 * @see TabelloneSingleton
 * @see Giocatore
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Gioco implements Serializable{
	
	private TabelloneSingleton tabellone;
	private List<Giocatore> giocatori;
	private Giocatore gTurno;
	private File log;
	
	/**
	 * Costruisce un'istanza di Gioco inizializzando il tabellone, la lista di giocatori,
	 * il giocatore corrente e il file di log.
	 */
	public Gioco() {
		tabellone = TabelloneSingleton.getIstanza();
		giocatori = new ArrayList<>();
		gTurno=null;
		log=new File("log.txt");
	}
	
	/**
	 * Restituisce il tabellone del gioco.
	 * 
	 * @return Il tabellone del gioco
	 */
	public TabelloneSingleton getTabellone() {
		return tabellone;
	}
	
	/**
	 * Restituisce la lista dei giocatori.
	 * 
	 * @return La lista dei giocatori
	 */
	public List<Giocatore> getGiocatori(){
		return giocatori;
	}
	/**
	 * Imposta la lista dei giocatori.
	 * 
	 * @param l La nuova lista dei giocatori
	 */
	public void setGiocatori(List<Giocatore> l) {
		giocatori=l;
	}
	/**
	 * Restituisce il giocatore del turno attuale.
	 * 
	 * @return Il giocatore del turno attuale
	 */
	public Giocatore getGTurno(){
		return gTurno;
	}
	/**
	 * Imposta il giocatore del turno attuale.
	 * 
	 * @param g Il giocatore del turno attuale
	 */
	public void setGTurno(Giocatore g) {
		gTurno=g;
	}
	/**
	 * Restituisce il file di log del gioco.
	 * 
	 * @return Il file di log del gioco
	 */
	public File getLog(){
		return log;
	}
	
	//SE POSSIAMO USARE stampaProprietà IN GiocatoreImpl, DIPENDE DA COSA DICE IL PROF
	
	/**
	 * Restituisce una rappresentazione in formato stringa dello stato del gioco.
	 * <p>
	 * La stringa include le informazioni sui giocatori, le loro proprietà, stazioni e servizi,
	 * e lo stato attuale del tabellone.
	 * </p>
	 * 
	 * @return Una stringa contenete lo stato del gioco
	 */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("\n- - - - - - - - - - - - - - - - - - - - -");
		sb.append("\nStato del gioco: ");
		for (Giocatore elem : giocatori) {
			sb.append("\n" + elem);
		    // Ordina le proprietà del giocatore per numero
	        List<Proprietà> proprietàOrdinate = new ArrayList<>(elem.getMyProprietà());
	        proprietàOrdinate.sort((p1, p2) -> Integer.compare(p1.getNumero(), p2.getNumero()));
	        
			sb.append("\n - Proprietà: ");
			if (elem.getMyProprietà().isEmpty()) {
				sb.append(String.format("Non ha proprietà"));
			} else {
				for (Proprietà prop : proprietàOrdinate)
					sb.append(String.format("\n%s, case: %d, affitto: %d$;", prop.getNome(), prop.getNumCase(), prop.getPrezzoPagamento())); 
			}
			
			sb.append("\n - Servizi: ");
			if (elem.getMyServizi().isEmpty()) {
				sb.append(String.format("Non ha servizi"));
			} else {
				for (Servizi prop : elem.getMyServizi())
					sb.append(String.format("\n%s, affitto: %d$ x lancio;", prop.getNome(), prop.getPrezzoPagamento()));
			}
			
			sb.append("\n - Stazioni: ");
			if (elem.getMyStazioni().isEmpty()) {
				sb.append(String.format("Non ha stazioni"));
			} else {
				for (Stazioni prop : elem.getMyStazioni())
					sb.append(String.format("\n%s, affitto: %d$;", prop.getNome(), prop.getPrezzoPagamento()));
			}
			
			sb.append("\n");
		}
		sb.append("\n");
		sb.append("\n" + tabellone);
		sb.append("\n- - - - - - - - - - - - - - - - - - - - -");
		return sb.toString();
	}

}
