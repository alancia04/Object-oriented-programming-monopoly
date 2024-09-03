package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.HashMap;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CreaProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

public class TabelloneImpl {

	// E' un po' cheattare, non so ancora bene come gestire dataModel e Impl
	private TabelloneSingleton tabellone;
	/**
	 * Tabellone delle implementazioni delle caselle: se nel Tabellone
	 * alla posizione n corrisponde la casella x, in mappaImpl alla posizione
	 * n corrisponde la CasellaService xImpl
	 */
	private HashMap<Integer, CasellaService> mappaImpl;

	public TabelloneImpl() {
		tabellone = TabelloneSingleton.getIstanza();
		mappaImpl = new HashMap<>();
	}

	public HashMap<Integer, CasellaService> getMappaImpl() {
		return mappaImpl;
	}

	
	/**
	 * Verifica su quale casella si trova il Giocatore passato come parametro,
	 * utilizzando la sua posizione
	 * @param g Giocatore
	 * @return Casella su cui si trova il giocatore
	 */
	public Casella controllaPosizione(Giocatore g) {
		return tabellone.getCorrispondenza().get(g.getPosizione());
	}

	/**
	 * Richiama il metodo azioni della casella su cui il giocatore è appena
	 * finito dopo uno spostamento
	 * @param gGiocatore
	 * @param tiImplementazione del Tabellone
	 */
	public void attivaCasella(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {
		mappaImpl.get(g.getPosizione()).azioni(g, ti, gimpl);
	}

	/**
	 * Crea il tabellone in modo dinamico: più sono i giocatori coinvolti
	 * nella partita, più il tabellone sarà grande. Per prima cosa vengono
	 * create le proprietà che verranno inserite nel tabellone, con 
	 * nomi presi da una enum rpeimpostata e prezzi sempre crescenti;
	 * poi viene creato il atbellone vero e proprio, cioè la varibile
	 * corrispondenza, associando adun Integer sempre crescente una
	 * particolare casella (e allo stesso modo, in mappaImpl viene associata
	 * la sua implementazione). Per creare il atbellone in modo dinamico, 
	 * un insieme di caselle con un ordine preimpostato viene inserito nel 
	 * tabellone un numero di volte pari al numero di giocarori
	 * @param nNumero di giocatori
	 */
	public void creaTabellone(int n) {

		// Creazione liste
		for (int i = 0; i < n * 3 * 2; i++) { // Per ogni giocatore aggiungo 2 terzine (cioè 6=3*2 proprietà)
			int cont = i + 1;
			int fattore = (cont - 1) / 3 + 1;
			ListaProprietà listaProprietà = ListaProprietà.values()[cont-1];
			tabellone.getListaProprietà().add(creaProprietà(() -> new Proprietà(
					ListaProprietà.values()[cont - 1].name(), TabelloneSingleton.PREZZO_ACQUISTO_COST * fattore,
					TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore,
					TabelloneSingleton.PREZZO_CASA_COST + TabelloneSingleton.PREZZO_ACQUISTO_COST * (fattore - 1), 
					listaProprietà,
					TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore)));
			// L'affitto base di una proprietà è il suo affitto iniziale
		}

		for (int i = 0; i < n; i++) { // Per ogni giocatore aggiungo 1 stazione
			int cont = i + 1;
			tabellone.getListaStazioni().add(creaProprietà(() -> new Stazioni(ListaStazioni.values()[cont - 1].name(),
					TabelloneSingleton.PREZZO_STAZIONE_COST, TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST)));
		}

		for (int i = 0; i < (n + 1) / 2; i++) { // Ogni 2 giocatori aggiungo 1 servizio
			int cont = i + 1;
			tabellone.getListaServizi().add(creaProprietà(() -> new Servizi(ListaServizi.values()[cont - 1].name(),
					TabelloneSingleton.PREZZO_SERVIZI_COST, TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST)));
		}

		// Costruzione tabellone
		int indice = 0;
		int iProprietà = 0;
		int iStazioni = 0;
		int iServizi = 0;

		tabellone.getCorrispondenza().put(indice, tabellone.getVia());
		mappaImpl.put(indice++, new ViaImpl());

		for (int i = 0; i < n; i++) { // Per ogni giocatore ripeto il set di caselle

			tabellone.getCorrispondenza().put(indice, tabellone.getTasse());
			mappaImpl.put(indice++, new TasseImpl());

			for (int j = 0; j < 3; j++) {
				tabellone.getCorrispondenza().put(indice, tabellone.getListaProprietà().get(iProprietà++));
				mappaImpl.put(indice++, new ProprietàImpl());
			}

			tabellone.getCorrispondenza().put(indice, tabellone.getImprevisti());
			mappaImpl.put(indice++, new ImprevistiImpl());

			tabellone.getCorrispondenza().put(indice, tabellone.getListaStazioni().get(iStazioni++));
			mappaImpl.put(indice++, new StazioniImpl());

			for (int j = 0; j < 3; j++) {
				tabellone.getCorrispondenza().put(indice, tabellone.getListaProprietà().get(iProprietà++));
				mappaImpl.put(indice++, new ProprietàImpl());
			}

			tabellone.getCorrispondenza().put(indice, tabellone.getProbabilità());
			mappaImpl.put(indice++, new ProbabilitàImpl());

			if (i % 2 == 0) { // Ogni 2 giocatori aggiungo un servizio e una prigione
				tabellone.getCorrispondenza().put(indice, tabellone.getListaServizi().get(iServizi++));
				mappaImpl.put(indice++, new ServiziImpl());

				tabellone.getCorrispondenza().put(indice, tabellone.getPrigioni());
				mappaImpl.put(indice++, new PrigioniImpl());
			}

		}

	}

	/**
	 * Metodo per la creazione delle proprietà
	 * @param <T>Tipo della proprietà da creare (Proprietà/Stazione/Servizio)
	 * @param cPMetodo per la creazione della proprietà (tramite lambda-expression)
	 * @return Proprietà creata
	 */
	public static <T extends CaselleProprietà> T creaProprietà(CreaProprietà<T> cP) {
		return cP.crea();
	}

}
