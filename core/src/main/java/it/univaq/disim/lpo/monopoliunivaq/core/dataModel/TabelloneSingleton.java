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
     * Inizializza le liste e le caselle speciali del tabellone.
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
     * 
     * @return La rappresentazione stringa del tabellone
     */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("Tabellone: ");
		for (int i = 0; i < corrispondenza.size(); i++) {
			sb.append(String.format("%d=%s - ", i, corrispondenza.get(i)));
		}
		sb.delete(sb.length()-2, sb.length()-1);
		sb.append("\n");
		return sb.toString();
	}

}
