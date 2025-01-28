package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Rappresenta un giocatore nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe astratta gestisce le informazioni di base di un giocatore, 
 * inclusi il nome, il portafoglio, la posizione sul tabellone, lo stato di prigione 
 * e le proprietà possedute (proprietà, stazioni, e servizi).
 * </p>
 * <p>
 * La classe implementa {@link Serializable} per consentire 
 * la serializzazione dello stato del giocatore, permettendo di salvare 
 * e ripristinare il suo stato durante il gioco.
 * </p>
 * 
 * @serial 
 */
@SuppressWarnings("serial") // Per serialVersionUID
public abstract class Giocatore implements Serializable {
	
	/**
	 * Il nome del giocatore.
	 */
	private String nome;
	
	/**
	 * La posizione del giocatore sul tabellone.
	 */
	private int posizione;
	
	/**
	 * I soldi del giocatore nel portafoglio.
	 */
	private int portafoglio;
	
	/**
	 * Indica se il giocatore è attualmente in prigione.
	 */
	private boolean inPrigione;
	
	/**
	 * Indica se il giocatore è un giocatore virtuale.
	 */
	private boolean isVirtuale;
	
	/**
	 * Il numero di turni che il giocatore ha già trascorso in prigione.
	 */
	private int turniInPrigione;
	
	/**
	 * La lista delle caselle che il giocatore possiede.
	 */
	private List<CasellaProprieta> myCaselle;
	
	/**
	 * La pedina del giocatore.
	 */
	private String pedina;
	
	/**
	 * Costruisce un'istanza di Giocatore con il nome specificato 
	 * e indica se il giocatore è virtuale.
	 * 
	 * @param n Il nome del giocatore
	 * @param v True se il giocatore è virtuale, false altrimenti
	 * @param p La pedina del giocatore
	 */
	public Giocatore(String n, boolean v, String p) {
		nome = n;
		posizione = 0;
		portafoglio = 500;
		inPrigione = false;
		isVirtuale = v;
		turniInPrigione = 0;
		myCaselle = new ArrayList<>();
		pedina = p;
	}
	
	/**
	 * Restituisce il nome del giocatore.
	 * 
	 * @return Il nome del giocatore.
	 */
	public String getNome() {
		return nome;
	}
	
	/**
	 * Restituisce la posizione attuale del giocatore sul tabellone di gioco.
	 * 
	 * @return La posizione del giocatore.
	 */
	public int getPosizione() {
		return posizione;
	}

	/**
	 * Imposta la posizione del giocatore sul tabellone di gioco.
	 * 
	 * @param p La nuova posizione del giocatore.
	 */
	public void setPosizione(int p) {
		posizione = p;
	}

	/**
	 * Restituisce il saldo del portafoglio del giocatore.
	 * 
	 * @return Il saldo del portafoglio del giocatore.
	 */
	public int getPortafoglio() {
		return portafoglio;
	}

	/**
	 * Imposta il saldo del portafoglio del giocatore.
	 * 
	 * @param p Il nuovo saldo del portafoglio del giocatore.
	 */
	public void setPortafoglio(int p) {
		portafoglio = p;
	}

	/**
	 * Restituisce true se il giocatore è in prigione, false altrimenti.
	 * 
	 * @return True se il giocatore è in prigione, false altrimenti.
	 */
	public boolean getInPrigione() {
		return inPrigione;
	}

	/**
	 * Imposta lo stato di prigionia del giocatore.
	 * 
	 * @param p True per mettere il giocatore in prigione, false per liberarlo.
	 */
	public void setInPrigione(boolean p) {
		inPrigione = p;
	}

	/**
	 * Restituisce il numero dei turni del giocatore in prigione.
	 * 
	 * @return Il numero di turni in prigione.
	 */
	public int getTurniInPrigione() {
		return turniInPrigione;
	}

	/**
	 * Imposta il numero dei turni del giocatore in prigione.
	 * 
	 * @param t Il nuovo numero di turni in prigione.
	 */
	public void setTurniInPrigione(int t) {
		turniInPrigione = t;
	}

	/**
	 * Restituisce la lista delle caselle possedute dal giocatore.
	 * 
	 * @return La lista delle caselle.
	 */
	public List<CasellaProprieta> getMyCaselle() {
		return myCaselle;
	}
	
	/**
	 * Restituisce true se il giocatore è virtuale, false altrimenti.
	 * 
	 * @return True se il giocatore è virtuale, false altrimenti.
	 */
	public boolean getIsVirtuale() {
		return isVirtuale;
	}
	
	/**
	 * Restituisce la pedina scelta dal giocatore.
	 * 
	 * @return La pedina acquisita dal giocatore.
	 */
	public String getPedina() {
		return pedina;
	}
	
	/**
	 * Restituisce una rappresentazione in formato stringa dello stato del giocatore,
	 * includendo il nome, il saldo del portafoglio e la posizione attuale sul tabellone.
	 * 
	 * @return Una stringa contenente il nome, il saldo del portafoglio e la posizione del giocatore.
	 */ 
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		StringBuilder sb1 = new StringBuilder(); //proprietà
		StringBuilder sb2 = new StringBuilder(); //stazioni
		StringBuilder sb3 = new StringBuilder(); //servizi

		sb.append(String.format("\nNome: %s - Pedina: %s - Soldi: %d$ - Posizione: %s", nome, pedina.toString(), portafoglio, TabelloneSingleton.getIstanza().getCorrispondenza().get(posizione).getNome()));
		Iterator<CasellaProprieta> it = myCaselle.iterator();
		List<Proprieta> listaProp = new ArrayList<>();
		while (it.hasNext()) {
			CasellaProprieta cP = it.next();
			if(cP.getColore().equals(Colorato.BLU)) { // è un servizio
				sb3.append(String.format("\n- %s, affitto: %d$ x lancio;", cP.getNome(), cP.getPrezzoPagamento()));
			}else if (cP.getColore().equals(Colorato.NERO_CHIARO)) { // è una stazione
				sb2.append(String.format("\n- %s, affitto: %d$;", cP.getNome(), cP.getPrezzoPagamento()));
			}else { // è una proprietà
				listaProp.add((Proprieta)cP);
			}
		}
		if (listaProp.isEmpty()) {
			sb1.append(" Non ha proprietà");
		} else {
			Collections.sort(listaProp);
			listaProp.forEach(p -> sb1.append((String.format("\n- %s, case: %s, affitto: %d$;",p.getNome(), ((Proprieta)p).getNumCase(), p.getPrezzoPagamento()))));
		}
		if (sb2.isEmpty()) {
			sb2.append(" Non ha consoles");
		}
		if (sb3.isEmpty()) {
			sb3.append(" Non ha abbonamenti");
		}
		return sb.append("\nProprietà:" + sb1 + "\nConsoles: " + sb2 + "\nAbbonamenti: " + sb3).toString();
	}
}
