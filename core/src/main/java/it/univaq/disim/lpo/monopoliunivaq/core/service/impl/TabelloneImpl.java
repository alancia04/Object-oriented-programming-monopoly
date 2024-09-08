package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CreaProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleAzioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

public class TabelloneImpl {

	/**
	 * Verifica su quale casella si trova il Giocatore passato come parametro,
	 * utilizzando la sua posizione
	 * 
	 * @param g Giocatore
	 * @return Casella su cui si trova il giocatore
	 */
	public Casella controllaPosizione(Giocatore g, GiocoImpl gimpl) {
		return gimpl.getGioco().getTabellone().getCorrispondenza().get(g.getPosizione());
	}

	/**
	 * Richiama il metodo azioni della casella su cui il giocatore è appena finito
	 * dopo uno spostamento
	 * 
	 * @param gGiocatore
	 * @param tiImplementazione del Tabellone
	 */
	public void attivaCasella(Giocatore g, GiocoImpl gimpl) {
	    Casella casella = controllaPosizione(g, gimpl);
	    String nomeCasella = casella.getNome();
		CasellaService casellaImpl = null;
		
		// Il VIA non viene considerato, non si attiva se ci finisci sopra, ma se lo attraversi
		if(nomeCasella.equals(ListaCaselleAzioni.VIA.name())) {
			return;
		} else if (nomeCasella.equals(ListaCaselleAzioni.IMPREVISTO.name())) {
			casellaImpl = new ImprevistiImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.PROBABILITà.name())) {
			casellaImpl = new ProbabilitàImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.TASSA.name())) {
			casellaImpl = new TasseImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.PRIGIONE.name())) {
			casellaImpl = new PrigioniImpl();
		} else {	// La casella è una CasellaProprietà
			CasellaService casellaService = null;
		    if (casella instanceof Stazioni) {
		        casellaService = new StazioniImpl();
		    } else if (casella instanceof Servizi) {
		        casellaService = new ServiziImpl();
		    } else if (casella instanceof Proprietà) {
		        casellaService = new ProprietàImpl();
		    }

		    if (casellaService != null) {
		        casellaService.azioni(g, gimpl);
		    }
		}
		if (casellaImpl != null) {
		casellaImpl.azioni(g, gimpl);
		}
	}

	/**
	 * Crea il tabellone in modo dinamico: più sono i giocatori coinvolti nella
	 * partita, più il tabellone sarà grande. Per prima cosa vengono create le
	 * proprietà che verranno inserite nel tabellone, con nomi presi da una enum
	 * rpeimpostata e prezzi sempre crescenti; poi viene creato il atbellone vero e
	 * proprio, cioè la varibile corrispondenza, associando adun Integer sempre
	 * crescente una particolare casella (e allo stesso modo, in mappaImpl viene
	 * associata la sua implementazione). Per creare il atbellone in modo dinamico,
	 * un insieme di caselle con un ordine preimpostato viene inserito nel tabellone
	 * un numero di volte pari al numero di giocarori
	 * 
	 * @param nNumero di giocatori
	 */
	public void creaTabellone(int n, GiocoImpl gimpl) {
		TabelloneSingleton tabellone = gimpl.getGioco().getTabellone();

		// Creazione liste
		for (int i = 0; i < n * 3 * 2; i++) { // Per ogni giocatore aggiungo 2 terzine (cioè 6=3*2 proprietà)
			int cont = i + 1;
			int fattore = (cont - 1) / 3 + 1;
			ListaProprietà listaProprietà = ListaProprietà.values()[cont - 1];
			tabellone.getListaProprietà()
					.add(creaProprietà(() -> new Proprietà(ListaProprietà.values()[cont - 1].name(),
							TabelloneSingleton.PREZZO_ACQUISTO_COST * fattore,
							TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore,
							TabelloneSingleton.PREZZO_CASA_COST
									+ TabelloneSingleton.PREZZO_ACQUISTO_COST * (fattore - 1),
							listaProprietà, TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore)));
			// L'affitto base di una proprietà è il suo affitto iniziale
		}

		for (int i = 0; i < n; i++) { // Per ogni giocatore aggiungo 1 stazione
			int index = i % ListaStazioni.values().length; // Usa l'indice modulo per cicli attraverso le stazioni
			tabellone.getListaStazioni().add(creaProprietà(() -> new Stazioni(ListaStazioni.values()[index].name(),
					TabelloneSingleton.PREZZO_STAZIONE_COST, TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST)));
		}

		for (int i = 0; i < (n + 1) / 2; i++) { // Ogni 2 giocatori aggiungo 1 servizio
			int index = i % ListaServizi.values().length; // Usa l'indice modulo per cicli attraverso i servizi
			tabellone.getListaServizi().add(creaProprietà(() -> new Servizi(ListaServizi.values()[index].name(),
					TabelloneSingleton.PREZZO_SERVIZI_COST, TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST)));
		}

		// Costruzione tabellone
		int indice = 0;
		int iProprietà = 0;
		int iStazioni = 0;
		int iServizi = 0;

	    for (int i = 0; i < n; i++) {
	        tabellone.getCorrispondenza().put(indice++, tabellone.getTasse());

	        for (int j = 0; j < 3; j++) {
	            if (iProprietà < tabellone.getListaProprietà().size()) {
	                tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprietà().get(iProprietà++));
	            } else {
	                // Gestisci il caso se non ci sono più proprietà
	                tabellone.getCorrispondenza().put(indice++, new Proprietà("Vuota", 0, 0, 0, null, 0));
	            }
	        }

	        tabellone.getCorrispondenza().put(indice++, tabellone.getImprevisti());

	        if (iStazioni < tabellone.getListaStazioni().size()) {
	            tabellone.getCorrispondenza().put(indice++, tabellone.getListaStazioni().get(iStazioni++));
	        } else {
	            // Gestisci il caso se non ci sono più stazioni
	            tabellone.getCorrispondenza().put(indice++, new Stazioni("Vuota", 0, 0));
	        }

	        for (int j = 0; j < 3; j++) {
	            if (iProprietà < tabellone.getListaProprietà().size()) {
	                tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprietà().get(iProprietà++));
	            } else {
	                // Gestisci il caso se non ci sono più proprietà
	                tabellone.getCorrispondenza().put(indice++, new Proprietà("Vuota", 0, 0, 0, null, 0));
	            }
	        }

	        tabellone.getCorrispondenza().put(indice++, tabellone.getProbabilità());

	        if (i % 2 == 0) {
	            if (iServizi < tabellone.getListaServizi().size()) {
	                tabellone.getCorrispondenza().put(indice++, tabellone.getListaServizi().get(iServizi++));
	            } else {
	                // Gestisci il caso se non ci sono più servizi
	                tabellone.getCorrispondenza().put(indice++, new Servizi("Vuoto", 0, 0));
	            }

	            tabellone.getCorrispondenza().put(indice++, tabellone.getPrigioni());
	        }
	    }
	}

	/**
	 * Metodo per la creazione delle proprietà
	 * 
	 * @param <T>Tipo  della proprietà da creare (Proprietà/Stazione/Servizio)
	 * @param cPMetodo per la creazione della proprietà (tramite lambda-expression)
	 * @return Proprietà creata
	 */
	public static <T extends CaselleProprietà> T creaProprietà(CreaProprietà<T> cP) {
		return cP.crea();
	}

}
