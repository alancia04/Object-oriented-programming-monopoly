package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleAzioni;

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

	public static TabelloneSingleton getIstanza() {
		if (istanza == null)
			istanza = new TabelloneSingleton();
		return istanza;
	}

	public List<Proprietà> getListaProprietà() {
		return listaProprietà;
	}

	public List<Stazioni> getListaStazioni() {
		return listaStazioni;
	}

	public List<Servizi> getListaServizi() {
		return listaServizi;
	}

	public Via getVia() {
		return via;
	}

	public Imprevisti getImprevisti() {
		return imprevisti;
	}

	public Probabilità getProbabilità() {
		return probabilità;
	}

	public Prigioni getPrigioni() {
		return prigioni;
	}

	public Tasse getTasse() {
		return tasse;
	}

	public HashMap<Integer, Casella> getCorrispondenza() {
		return corrispondenza;
	}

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
