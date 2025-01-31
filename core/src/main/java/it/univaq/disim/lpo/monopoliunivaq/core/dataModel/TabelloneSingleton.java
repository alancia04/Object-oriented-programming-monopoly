package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * Rappresenta il tabellone di gioco nel MonopoliUnivaq, implementato con pattern
 * singleton.
 * <p>
 * Questa classe gestisce le varie caselle del tabellone, incluse le Proprietà,
 * Stazioni, Servizi, e le caselle Azioni: Imprevisti, Probabilità, Tasse, Via e
 * Prigione. Fornisce metodi per accedere a queste caselle e alla mappa di
 * corrispondenza tra i numeri e le caselle del tabellone.
 * </p>
 * <p>
 * La classe utilizza il pattern Singleton per garantire che ci sia una sola
 * istanza del tabellone durante il gioco. Implementa inoltre
 * {@link Serializable} per consentire la serializzazione dello stato del
 * tabellone.
 * </p>
 * 
 * @serial
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class TabelloneSingleton implements Serializable {
	
	/**
	 * L'istanza del TabelloneSingleton.
	 */
	private static TabelloneSingleton istanza;
	
	/**
	 * La lista delle proprietà presenti nel tabellone.
	 */
	private List<Proprieta> listaProprieta;
	
	/**
	 * La lista delle stazioni presenti nel tabellone.
	 */
	private List<Stazione> listaStazioni;
	
	/**
	 * La lista dei servizi presenti nel tabellone.
	 */
	private List<Servizio> listaServizi;
	
	/**
	 * La casella "Via" nel tabellone.
	 */
	private Via via;
	
	/**
	 * La casella "Imprevisto" nel tabellone.
	 */
	private Imprevisto imprevisti;
	
	/**
	 * La casella "Probabilità" nel tabellone.
	 */
	private Probabilita probabilita;
	
	/**
	 * La casella "Tassa" nel tabellone.
	 */
	private Tassa tasse;
	
	/**
	 * La casella "Prigione" nel tabellone.
	 */
	private Prigione prigioni;
	
	/**
	 * La mappa associa ogni numero di casella a una casella specifica.
	 */
	private HashMap<Integer, Casella> corrispondenza;
	
	/**
	 * Il prezzo di acquisto di una proprietà.
	 */
	public static final int PREZZO_ACQUISTO_COST = 50;
	
	/**
	 * Il prezzo di affitto per una proprietà.
	 */
	public static final int PREZZO_PAGAMENTO_PROPRIETà_COST = 20;
	
	/**
	 * Il costo per acquistare una casa su una proprietà.
	 */
	public static final int PREZZO_CASA_COST = 100;
	
	/**
	 * Il prezzo di acquisto di una stazione (console).
	 */
	public static final int PREZZO_STAZIONE_COST = 200;
	
	/**
	 * Il prezzo di affitto per una stazione (console).
	 */
	public static final int PREZZO_PAGAMENTO_STAZIONI_COST = 50;
	
	/**
	 * Il prezzo di acquisto di un servizio (abbonamento).
	 */
	public static final int PREZZO_SERVIZI_COST = 150;
	
	/**
	 * Il prezzo di affitto per un servizio (abbonamento).
	 */
	public static final int PREZZO_PAGAMENTO_SERVIZI_COST = 20;
	
	/**
	 * L'importo della tassa che un giocatore deve pagare quando atterra sulla casella "Tasse".
	 */
	public static final int IMPORTO_TASSA = 150;

	/**
	 * Costruttore privato per garantire il pattern Singleton.
	 * <p>
	 * Inizializza le liste delle caselle del tabellone, incluse le proprietà,
	 * stazioni, servizi e le caselle speciali.
	 * </p>
	 * 
	 */
	private TabelloneSingleton() {
		listaProprieta = new ArrayList<>();
		listaStazioni = new ArrayList<>();
		listaServizi = new ArrayList<>();
		via = new Via(ListaCaselleAzioni.VIA.name());
		imprevisti = new Imprevisto(ListaCaselleAzioni.IMPREVISTO.name());
		probabilita = new Probabilita(ListaCaselleAzioni.PROBABILITà.name());
		tasse = new Tassa(ListaCaselleAzioni.TASSA.name());
		prigioni = new Prigione(ListaCaselleAzioni.PRIGIONE.name());
		corrispondenza = new HashMap<>();
	}

	/**
	 * Restituisce l'istanza singleton del tabellone. Se non esiste, viene creata
	 * una nuova istanza.
	 * 
	 * @return L'istanza singleton del tabellone.
	 */
	public static TabelloneSingleton getIstanza() {
		if (istanza == null)
			istanza = new TabelloneSingleton();
		return istanza;
	}

	/**
	 * Setta l'unica istanza del tabellone al parametro.
	 * 
	 * @param tab Tabellone da caricare.
	 */
	public void setIstanza(TabelloneSingleton tab) {
		istanza = tab;
	}

	/**
	 * Restituisce la lista delle proprietà nel tabellone.
	 * 
	 * @return La lista delle proprietà.
	 */
	public List<Proprieta> getListaProprieta() {
		return listaProprieta;
	}

	/**
	 * Restituisce la lista delle stazioni nel tabellone.
	 * 
	 * @return La lista delle stazioni.
	 */
	public List<Stazione> getListaStazioni() {
		return listaStazioni;
	}

	/**
	 * Restituisce la lista dei servizi nel tabellone.
	 * 
	 * @return La lista dei servizi.
	 */
	public List<Servizio> getListaServizi() {
		return  listaServizi;
	}

	/**
	 * Restituisce la casella "Via" del tabellone.
	 * 
	 * @return La casella "Via".
	 */
	public Via getVia() {
		return via;
	}

	/**
	 * Restituisce la casella "Imprevisti" del tabellone.
	 * 
	 * @return La casella "Imprevisti".
	 */
	public Imprevisto getImprevisti() {
		return imprevisti;
	}

	/**
	 * Restituisce la casella "Probabilità" del tabellone.
	 * 
	 * @return La casella "Probabilità".
	 */
	public Probabilita getProbabilita() {
		return probabilita;
	}

	/**
	 * Restituisce la casella "Tasse" del tabellone.
	 * 
	 * @return La casella "Tasse".
	 */
	public Prigione getPrigioni() {
		return prigioni;
	}

	/**
	 * Restituisce la casella "Prigioni" del tabellone.
	 * 
	 * @return La casella "Prigioni".
	 */
	public Tassa getTasse() {
		return tasse;
	}

	/**
	 * Restituisce la mappa di corrispondenza tra i numeri e le caselle del
	 * tabellone.
	 * 
	 * @return La mappa di corrispondenza.
	 */
	public HashMap<Integer, Casella> getCorrispondenza() {
		return corrispondenza;
	}

}
