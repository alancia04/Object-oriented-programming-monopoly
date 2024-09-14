package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleAzioni;

/**
 * Rappresenta il tabellone di gioco nel MonopoliUnivaq, implementato come singleton.
 * <p>
 * Questa classe gestisce le varie caselle del tabellone, incluse le Proprietà, Stazioni, Servizi,
 * e le caselle Azioni: Imprevisti, Probabilità, Tasse, Via e Prigione.
 * Fornisce metodi per accedere a queste caselle e alla mappa di corrispondenza tra 
 * i numeri e le caselle del tabellone.
 * </p>
 * <p>
 * La classe utilizza il pattern Singleton per garantire che ci sia una sola istanza del tabellone
 * durante il gioco. Implementa inoltre {@link Serializable} per consentire la serializzazione
 * dello stato del tabellone.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class TabelloneSingleton implements Serializable{

	private static TabelloneSingleton istanza;
	private List<Proprietà> listaProprietà;
	private List<Stazioni> listaStazioni;
	private List<Servizi> listaServizi;
	private Via via;
	private Imprevisti imprevisti;
	private Probabilità probabilità;
	private Tasse tasse;
	private Prigioni prigioni;
	private HashMap<Integer, Casella> corrispondenza;

	public static final int PREZZO_ACQUISTO_COST = 50;
	public static final int PREZZO_PAGAMENTO_PROPRIETà_COST = 20;
	public static final int PREZZO_CASA_COST = 100;

	public static final int PREZZO_STAZIONE_COST = 200;
	public static final int PREZZO_PAGAMENTO_STAZIONI_COST = 50;

	public static final int PREZZO_SERVIZI_COST = 150;
	public static final int PREZZO_PAGAMENTO_SERVIZI_COST = 20;
	
    /**
     * Costruttore privato per garantire il pattern Singleton.
     * <p>
     * Inizializza le liste delle caselle del tabellone, incluse le proprietà, stazioni, servizi
     * e le caselle speciali.
     * </p>
     * 
     */
	private TabelloneSingleton() {
		listaProprietà = new ArrayList<>();
		listaStazioni = new ArrayList<>();
		listaServizi = new ArrayList<>();
		via = new Via(ListaCaselleAzioni.VIA.name());
		imprevisti = new Imprevisti(ListaCaselleAzioni.IMPREVISTO.name());
		probabilità = new Probabilità(ListaCaselleAzioni.PROBABILITà.name());
		tasse = new Tasse(ListaCaselleAzioni.TASSA.name());
		prigioni = new Prigioni(ListaCaselleAzioni.PRIGIONE.name());
		corrispondenza = new HashMap<>();
	}
	
	/**
     * Restituisce l'istanza singleton del tabellone.
     * Se non esiste, viene creata una nuova istanza.
     * 
     * @return L'istanza singleton del tabellone
     */
	public static TabelloneSingleton getIstanza() {
		if (istanza == null)
			istanza = new TabelloneSingleton();
		return istanza;
	}
	
	/**
     * Restituisce la lista delle proprietà nel tabellone.
     * 
     * @return La lista delle proprietà
     */
	public List<Proprietà> getListaProprietà() {
		return listaProprietà;
	}

    /**
     * Restituisce la lista delle stazioni nel tabellone.
     * 
     * @return La lista delle stazioni
     */
	public List<Stazioni> getListaStazioni() {
		return listaStazioni;
	}
	
	/**
     * Restituisce la lista dei servizi nel tabellone.
     * 
     * @return La lista dei servizi
     */
	public List<Servizi> getListaServizi() {
		return listaServizi;
	}
	
    /**
     * Restituisce la casella "Via" del tabellone.
     * 
     * @return La casella "Via"
     */
	public Via getVia() {
		return via;
	}

    /**
     * Restituisce la casella "Imprevisti" del tabellone.
     * 
     * @return La casella "Imprevisti"
     */
	public Imprevisti getImprevisti() {
		return imprevisti;
	}
	
    /**
     * Restituisce la casella "Probabilità" del tabellone.
     * 
     * @return La casella "Probabilità"
     */
	public Probabilità getProbabilità() {
		return probabilità;
	}
	
    /**
     * Restituisce la casella "Tasse" del tabellone.
     * 
     * @return La casella "Tasse".
     */
	public Prigioni getPrigioni() {
		return prigioni;
	}

    /**
     * Restituisce la casella "Prigioni" del tabellone.
     * 
     * @return La casella "Prigioni"
     */
	public Tasse getTasse() {
		return tasse;
	}
	
	/**
     * Restituisce la mappa di corrispondenza tra i numeri e le caselle del tabellone.
     * 
     * @return La mappa di corrispondenza
     */
	public HashMap<Integer, Casella> getCorrispondenza() {
		return corrispondenza;
	}
	
    /**
     * Restituisce una rappresentazione in formato stringa del tabellone.
     * La visualizzazione mostra tutte le caselle del tabellone disposte come nel gioco.
     * 
     * @return Una stringa che rappresenta il tabellone
     */
	@Override
	public String toString() {
		int lunghezzaCella = 25; // Lunghezza di "Probabilità" +2 (1 spazio a sx, 1 spazio a dx)
		int row = corrispondenza.size() / 4 + 1;
		// Se il numero delle caselle è divisibile per 4, avrò un tabellone Quadrato,
		// altrimenti è a forma di rettangolo con 1 colonna in più
		int col = (corrispondenza.size() % 4 == 0) ? row : row + 1;

		// Creazione della matrice
		String[][] tabArray = new String[row][col];
		int indice = 0;
		// Lato superiore (da sinistra a destra)
		for (int i = 0; i < col; i++) {
			String nome = corrispondenza.get(indice++).getNome();
			int spazi = (lunghezzaCella - nome.length()) / 2;
			tabArray[0][i] = " ".repeat(spazi) + nome + " ".repeat(spazi);
		}

		// Lato destro (dall'alto verso il basso)
		for (int i = 1; i < row; i++) {
				String nome = corrispondenza.get(indice++).getNome();
				int spazi = (lunghezzaCella - nome.length()) / 2;
				tabArray[i][col - 1] = " ".repeat(spazi) + nome + " ".repeat(spazi);
		}

		// Lato inferiore (da destra a sinistra)
		for (int i = col - 2; i >= 0; i--) {
			String nome = corrispondenza.get(indice++).getNome();
			int spazi = (lunghezzaCella - nome.length()) / 2;
			tabArray[row - 1][i] = " ".repeat(spazi) + nome + " ".repeat(spazi);
		}

		// Lato sinistro (dal basso verso l'alto)
		for (int i = row - 2; i > 0; i--) {
				String nome = corrispondenza.get(indice++).getNome();
				int spazi = (lunghezzaCella - nome.length()) / 2;
				tabArray[i][0] = " ".repeat(spazi) + nome + " ".repeat(spazi);
		}

		StringBuilder sb = new StringBuilder();
		sb.append("Tabellone: ----->\n");
		for (int i = 0; i < row; i++) {
			for (int j = 0; j < col; j++) {
				if (tabArray[i][j] != null) {
					sb.append(tabArray[i][j]);
				} else {
					sb.append(" ".repeat(lunghezzaCella)); // Celle vuote
				}
			}
			sb.append("\n");
		}

		return sb.toString();
	}


}
