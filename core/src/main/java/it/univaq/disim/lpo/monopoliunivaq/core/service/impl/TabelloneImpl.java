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
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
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
	 * @param g Giocatore
	 * @param gimpl L'istanza di {@link GiocoImpl}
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
			CaselleProprietà casellaP = (CaselleProprietà) casella;
		    if (CaselleProprietàImpl.getTipoProprietà(casellaP).equals(ListaCaselleProprietà.STAZIONE)) {
		        casellaImpl = new StazioniImpl();
		    } else if (CaselleProprietàImpl.getTipoProprietà(casellaP).equals(ListaCaselleProprietà.SERVIZIO)) {
		        casellaImpl = new ServiziImpl();
		    } else { // if (CaselleProprietàImpl.getTipoProprietà(nomeCasella).equals(ListaCaselleProprietà.PROPRIETà)) 
		        casellaImpl = new ProprietàImpl();
		    }
		}
		casellaImpl.azioni(g, gimpl);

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
	 * @param n Numero di giocatori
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
							listaProprietà, 
							TabelloneSingleton.PREZZO_CASA_COST
									+ TabelloneSingleton.PREZZO_ACQUISTO_COST * (fattore - 1),
							TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore)));
			// L'affitto base di una proprietà è il suo affitto iniziale
		}

		for (int i = 0; i < n; i++) { // Per ogni giocatore aggiungo 1 stazione
			int cont = i;
			tabellone.getListaStazioni().add(creaProprietà(() -> new Stazioni(ListaStazioni.values()[cont].name(),
					TabelloneSingleton.PREZZO_STAZIONE_COST, TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST, ListaStazioni.values()[cont])));
		}

		for (int i = 0; i < (n + 1) / 2; i++) { // Ogni 2 giocatori aggiungo 1 servizio
			int cont = i;
			tabellone.getListaServizi().add(creaProprietà(() -> new Servizi(ListaServizi.values()[cont].name(),
					TabelloneSingleton.PREZZO_SERVIZI_COST, TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST, ListaServizi.values()[cont])));
		}

		// Costruzione tabellone
		int indice = 0;
		int iProprietà = 0;
		int iStazioni = 0;
		int iServizi = 0;
		
		tabellone.getCorrispondenza().put(indice++, tabellone.getVia());
		
		if(n % 2 == 0) // Per gestire la forma rettangolare del Tabellone (Numero di caselle tot sempre pari)
			tabellone.getCorrispondenza().put(indice++, tabellone.getImprevisti());

	    for (int i = 0; i < n; i++) { // Per ogni giocatore ripeto il set di Caselle
	    	
	        for (int j = 0; j < 3; j++) {
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprietà().get(iProprietà++));
	        }
	        
	        tabellone.getCorrispondenza().put(indice++, tabellone.getProbabilità());

	        tabellone.getCorrispondenza().put(indice++, tabellone.getListaStazioni().get(iStazioni++));
	        
	        for (int j = 0; j < 3; j++) {
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprietà().get(iProprietà++));
	        }
	        
	        if(i % 2 == 0)
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getImprevisti());
	        else
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getTasse());

	        if (i % 2 == 0) {
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getListaServizi().get(iServizi++));
	        	tabellone.getCorrispondenza().put(indice++, tabellone.getPrigioni());
	        }
	            
	    }
	}

	/**
	 * Metodo per la creazione delle proprietà
	 * 
	 * @param <T> Tipo  della proprietà da creare (Proprietà/Stazione/Servizio)
	 * @param c PMetodo per la creazione della proprietà (tramite lambda-expression)
	 * @return Proprietà creata
	 */
	public static <T extends CaselleProprietà> T creaProprietà(CreaProprietà<T> cP) {
		return cP.crea();
	}
	
	/**
     * Funzione per rimuovere i codici ANSI (colori) dal testo.
     *
     * @param testo Il testo da cui rimuovere i codici ANSI
     * @return Il testo senza codici ANSI
     */
    public static String rimuoviAnsi(String testo) {
        return testo.replaceAll("\\e\\[[;\\d]*m", ""); // Rimuove i codici ANSI
    }

    /**
     * Funzione per calcolare la lunghezza del testo ignorando i codici ANSI.
     *
     * @param testo Il testo di cui calcolare la lunghezza
     * @return La lunghezza reale del testo senza i codici ANSI
     */
    public static int lunghezzaReale(String testo) {
        return rimuoviAnsi(testo).length();
    }

    /**
     * Funzione per centrare il testo in una cella.
     *
     * @param testo Il testo da centrare
     * @param lunghezzaCella La lunghezza totale della cella in cui centrare il testo
     * @return Il testo centrato all'interno della cella. Se il testo è più lungo della cella, viene tronco
     */
    public static String centraTesto(String testo, int lunghezzaCella) {
        int lunghezzaTesto = lunghezzaReale(testo); // Calcola la lunghezza effettiva senza i codici ANSI

        if (lunghezzaTesto >= lunghezzaCella) {
            // Se il testo è più lungo della cella, lo tronchiamo
            return rimuoviAnsi(testo).substring(0, lunghezzaCella - 1) + " ";
        }
        int spazi = (lunghezzaCella - lunghezzaTesto) / 2;
        return " ".repeat(spazi) + testo + " ".repeat(spazi + (lunghezzaCella - lunghezzaTesto) % 2);
    }
}
