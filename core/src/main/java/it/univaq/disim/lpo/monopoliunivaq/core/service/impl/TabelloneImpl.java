package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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
	 * @param g     Giocatore
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void attivaCasella(Giocatore g, GiocoImpl gimpl) {
		Casella casella = controllaPosizione(g, gimpl);
		String nomeCasella = casella.getNome();
		CasellaService casellaImpl = null;

		// Il Via non viene considerato, non si attiva se ci finisci sopra, ma se lo
		// attraversi
		if (nomeCasella.equals(ListaCaselleAzioni.VIA.name())) {
			return;
		} else if (nomeCasella.equals(ListaCaselleAzioni.IMPREVISTO.name())) {
			casellaImpl = new ImprevistiImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.PROBABILITà.name())) {
			casellaImpl = new ProbabilitàImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.TASSA.name())) {
			casellaImpl = new TasseImpl();
		} else if (nomeCasella.equals(ListaCaselleAzioni.PRIGIONE.name())) {
			casellaImpl = new PrigioniImpl();
		} else { // La casella è una CasellaProprietà
			CaselleProprietà casellaP = (CaselleProprietà) casella;
			if (CaselleProprietàImpl.getTipoProprietà(casellaP).equals(ListaCaselleProprietà.STAZIONE)) {
				casellaImpl = new StazioniImpl();
			} else if (CaselleProprietàImpl.getTipoProprietà(casellaP).equals(ListaCaselleProprietà.SERVIZIO)) {
				casellaImpl = new ServiziImpl();
			} else { // if
						// (CaselleProprietàImpl.getTipoProprietà(nomeCasella).equals(ListaCaselleProprietà.PROPRIETà))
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
							TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore, listaProprietà,
							TabelloneSingleton.PREZZO_CASA_COST // Per far aumentare più lentamente il prezzo delle case
									+ TabelloneSingleton.PREZZO_ACQUISTO_COST * (fattore - 1),
							TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore)));
			// L'affitto base di una proprietà è il suo affitto iniziale
		}

		for (int i = 0; i < n; i++) { // Per ogni giocatore aggiungo 1 stazione
			int cont = i;
			tabellone.getListaStazioni()
					.add(creaProprietà(() -> new Stazioni(ListaStazioni.values()[cont].name(),
							TabelloneSingleton.PREZZO_STAZIONE_COST, TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST,
							ListaStazioni.values()[cont])));
		}

		for (int i = 0; i < (n + 1) / 2; i++) { // Ogni 2 giocatori aggiungo 1 servizio
			int cont = i;
			tabellone.getListaServizi()
					.add(creaProprietà(() -> new Servizi(ListaServizi.values()[cont].name(),
							TabelloneSingleton.PREZZO_SERVIZI_COST, TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST,
							ListaServizi.values()[cont])));
		}

		// Costruzione tabellone
		int indice = 0;
		int iProprietà = 0;
		int iStazioni = 0;
		int iServizi = 0;

		tabellone.getCorrispondenza().put(indice++, tabellone.getVia());

		if (n % 2 == 0) // Per gestire la forma rettangolare del Tabellone (Numero di caselle tot sempre
						// pari)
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

			if (i % 2 == 0) {
				tabellone.getCorrispondenza().put(indice++, tabellone.getImprevisti());
				tabellone.getCorrispondenza().put(indice++, tabellone.getListaServizi().get(iServizi++));
				tabellone.getCorrispondenza().put(indice++, tabellone.getPrigioni());
			}
			else
				tabellone.getCorrispondenza().put(indice++, tabellone.getTasse());

		}
	}

	/**
	 * Metodo per la creazione delle proprietà
	 * 
	 * @param <T> Tipo della proprietà da creare (Proprietà/Stazione/Servizio)
	 * @param c   PMetodo per la creazione della proprietà (tramite
	 *            lambda-expression)
	 * @return Proprietà creata
	 */
	public <T extends CaselleProprietà> T creaProprietà(CreaProprietà<T> cP) {
		return cP.crea();
	}

	/**
	 * Restituisce una rappresentazione in formato stringa del tabellone. La
	 * visualizzazione mostra tutte le caselle del tabellone disposte come nel
	 * gioco.
	 * <p>
	 * Il tabellone è rappresentato come una matrice di stringhe, dove ogni cella
	 * contiene il nome centrato di un elemento della corrispondenza. Le celle sono
	 * riempite seguendo un percorso a spirale: partendo dall'angolo superiore
	 * sinistro, si procede verso destra, poi verso il basso, verso sinistra e
	 * infine verso l'alto.
	 * </p>
	 * <p>
	 * La lunghezza di ogni cella è fissata a 15 caratteri per garantire un
	 * allineamento uniforme. Se una cella non contiene un elemento, viene riempita
	 * con spazi vuoti.
	 * </p>
	 * 
	 * @return Una stringa che rappresenta il tabellone
	 */

	/*
	 * public String stampaTabellone(GiocoImpl gimpl) { int lunghezzaCella = 15; //
	 * Lunghezza di una cella ridotta // int righe = corrispondenza.size() / 4 + 1;
	 * // Calcolo del numero di righe // int colonne = (corrispondenza.size() % 4 ==
	 * 0) ? righe : righe + 1; // // Calcolo del numero di colonne // colonne e
	 * righe sono incrementate di 1 per lo spazio dedicato alle pedine int colonne =
	 * 8 + 1; // In base allo spazio sul terminale int righe =
	 * (corrispondenza.size() - colonne * 2) / 2 + 2 + 1;
	 * 
	 * // Creazione della matrice per il tabellone String[][] tabArray = new
	 * String[righe][colonne]; int indice = 0;
	 * 
	 * // Lato superiore (da sinistra a destra) for (int i = 1; i < colonne - 2;
	 * i++) { String nome = corrispondenza.get(indice++).getNome(); tabArray[1][i] =
	 * TabelloneImpl.centraTesto(nome, lunghezzaCella); }
	 * 
	 * // Lato destro (dall'alto verso il basso) for (int i = 2; i < righe - 2; i++)
	 * { String nome = corrispondenza.get(indice++).getNome(); tabArray[i][colonne -
	 * 2] = TabelloneImpl.centraTesto(nome, lunghezzaCella); }
	 * 
	 * // Lato inferiore (da destra a sinistra) for (int i = colonne - 3; i >= 0;
	 * i--) { String nome = corrispondenza.get(indice++).getNome(); tabArray[righe -
	 * 2][i] = TabelloneImpl.centraTesto(nome, lunghezzaCella); }
	 * 
	 * // Lato sinistro (dal basso verso l'alto) for (int i = righe - 3; i > 0; i--)
	 * { String nome = corrispondenza.get(indice++).getNome(); tabArray[i][1] =
	 * TabelloneImpl.centraTesto(nome, lunghezzaCella); }
	 * 
	 * StringBuilder sb = new StringBuilder(); sb.append("Tabellone: ----->\n");
	 * 
	 * // Aggiunge la linea superiore del tabellone sb.append("+"); for (int j = 0;
	 * j < colonne; j++) { sb.append("-".repeat(lunghezzaCella)); sb.append("+"); }
	 * sb.append("\n");
	 * 
	 * // Aggiunge le righe del tabellone for (int i = 0; i < righe; i++) {
	 * sb.append("|"); // Inizio della riga for (int j = 0; j < colonne; j++) { //
	 * Controllo per le celle ai bordi del tabellone if (i == 0 || i == righe - 1 ||
	 * j == 0 || j == colonne - 1 || j == colonne - 2) { if (tabArray[i][j] != null)
	 * { sb.append(tabArray[i][j]); } else { sb.append(" ".repeat(lunghezzaCella));
	 * } sb.append("|"); // Fine della cella } else {
	 * sb.append(" ".repeat(lunghezzaCella + 1)); // Spazio per le celle centrali }
	 * } sb.append("\n");
	 * 
	 * // Aggiungi la linea inferiore della riga sb.append("+"); for (int j = 0; j <
	 * colonne; j++) { // Controllo per le celle ai bordi del tabellone if (i == 0
	 * || i == righe - 1 || i == righe - 2 || j == 0 || j == colonne - 1) { //
	 * Controllo per le celle centrali // Sistema la centralizzazione dei segni.
	 * Escluso per cI/F e rI/F if (i != 0 && j != 0 && i != righe - 1 && i != righe
	 * - 2) { sb.append(" ".repeat(colonne - 3)); // colonne-3 // righe-2
	 * sb.append("+"); } sb.append("-".repeat(lunghezzaCella)); sb.append("+"); }
	 * else { sb.append(" ".repeat(lunghezzaCella)); // Spazio per le celle centrali
	 * } } sb.append("\n"); }
	 * 
	 * return sb.toString(); }
	 */

	public String stampaTabellone(GiocoImpl gimpl) {
		HashMap<Integer, Casella> listaCaselle = gimpl.getGioco().getTabellone().getCorrispondenza();
		int lunghezzaTab = listaCaselle.size();
		final int lunghezzaCella = 15; // Lunghezza di una cella ridotta
		final int colonne = 9; // Spazio massimo per il terminale di Maven
		int righe = (lunghezzaTab - (colonne - 2) * 2) / 2 + 4; // 4 righe per includere i bordi e i lati superiore e inferiore

		// Creazione della matrice per il tabellone
		String[][] tabArray = new String[righe][colonne];
		int indice = 0;
		// Mappa posizione-giocatore
		HashMap<Integer, List<Giocatore>> posGiocatori = new HashMap<>();
		for (Giocatore g : gimpl.getGioco().getGiocatori()) {
			posGiocatori.putIfAbsent(g.getPosizione(), new ArrayList<>());
			posGiocatori.get(g.getPosizione()).add(g);
		}

		// Lato superiore (da sinistra a destra)
		for (int j = 1; j < colonne - 1; j++) {
			if (posGiocatori.containsKey(indice)) {
				for (Giocatore g : posGiocatori.get(indice)) {
					if (tabArray[0][j] == null) {
						tabArray[0][j] = g.getPedina().toString();
					} else {
						tabArray[0][j] += g.getPedina().toString();
					}
				}
			}
			String nome = listaCaselle.get(indice++).getNome();
			tabArray[1][j] = centraTesto(nome, lunghezzaCella);
		}
		
		// Allinea le pedine
		for(int j = 0; j < colonne; j++) {
			if(tabArray[0][j] != null)
				tabArray[0][j] = centraTesto(tabArray[0][j], lunghezzaCella);	
		}

		// Lato destro (dall'alto verso il basso)
		for (int i = 2; i < righe - 2; i++) {
			if (posGiocatori.containsKey(indice)) {
				for (Giocatore g : posGiocatori.get(indice)) {
					if (tabArray[i][colonne - 1] == null) {
						tabArray[i][colonne - 1] = g.getPedina().toString();
					} else {
						tabArray[i][colonne - 1] += g.getPedina().toString();
					}
				}
			}
			String nome = listaCaselle.get(indice++).getNome();
			tabArray[i][colonne - 2] = centraTesto(nome, lunghezzaCella);
		}
		
		// Allinea le pedine
		for(int i = 0; i < righe; i++) {
			if(tabArray[i][colonne - 1] != null)
				tabArray[i][colonne - 1] = tabArray[i][colonne - 1] + " ".repeat(lunghezzaCella - tabArray[i][colonne - 1].length());				
		}

		// Lato inferiore (da destra a sinistra)
		for (int j = colonne - 2; j > 0; j--) {
			if (posGiocatori.containsKey(indice)) {
				for (Giocatore g : posGiocatori.get(indice)) {
					if (tabArray[righe - 1][j] == null) {
						tabArray[righe - 1][j] = g.getPedina().toString();
					} else {
						tabArray[righe - 1][j] += g.getPedina().toString();
					}
				}
			}
			String nome = listaCaselle.get(indice++).getNome();
			tabArray[righe - 2][j] = centraTesto(nome, lunghezzaCella);
		}
		
		// Allinea le pedine
		for(int j = 0; j < colonne; j++) {
			if(tabArray[righe - 1][j] != null)
				tabArray[righe - 1][j] = centraTesto(tabArray[righe - 1][j], lunghezzaCella);	
		}

		// Lato sinistro (dal basso verso l'alto)
		for (int i = righe - 3; i > 1; i--) {
			if (posGiocatori.containsKey(indice)) {
				for (Giocatore g : posGiocatori.get(indice)) {
					if (tabArray[i][0] == null) {
						tabArray[i][0] = g.getPedina().toString();
					} else {
						tabArray[i][0] += g.getPedina().toString();
					}
				}
			}
			String nome = listaCaselle.get(indice++).getNome();
			tabArray[i][1] = centraTesto(nome, lunghezzaCella);
		}
		
		// Allinea le pedine
		for(int i = 0; i < righe; i++) {
			if(tabArray[i][0] != null)
				tabArray[i][0] = " ".repeat(lunghezzaCella - tabArray[i][0].length()) + tabArray[i][0];				
		}

		// Stampa del tabellone

		StringBuilder sb = new StringBuilder();
		sb.append("Tabellone: ----->\n");
		
			/*// Aggiungi la linea inferiore della riga
			sb.append("+");
			for (int j = 0; j < colonne; j++) {
				// Controllo per le celle ai bordi del tabellone
				if (i == 0 || i == righe - 1 || i == righe - 2 || j == 0 || j == colonne - 1) {
					// Controllo per le celle centrali
					// Sistema la centralizzazione dei segni. Escluso per cI/F e rI/F
					if (i != 0 && j != 0 && i != righe - 1 && i != righe - 2) {
						sb.append(" ".repeat(colonne - 3)); // colonne-3
															// righe-2
						sb.append("+");
					}
					sb.append("-".repeat(lunghezzaCella));
					sb.append("+");
				} else {
					sb.append(" ".repeat(lunghezzaCella)); // Spazio per le celle centrali
				}
			}
			sb.append("\n");
		}*/
		
		// Aggiunge la linea superiore del tabellone
		sb.append("+");
		for (int j = 0; j < colonne; j++) {
			sb.append("-".repeat(lunghezzaCella));
			sb.append("+");
		}
		sb.append("\n");

		// Stampa celle
		for (int i = 0; i < righe; i++) {
			sb.append("|");
			for (int j = 0; j < colonne; j++) {
				if(i == 0 || i == righe - 1 || j == 0 || j == colonne - 1
						|| i == 1 || i == righe - 2 || j == 1 || j == colonne - 2) {
					if (tabArray[i][j] == null) {
						sb.append(" ".repeat(lunghezzaCella) + "|");
					} else {
						sb.append(tabArray[i][j] + "|");
					}
				}
				else
					sb.append(" ".repeat(lunghezzaCella + 1)); // Spazio per le celle centrali
			}
			sb.append("\n");
			
			// Riga inferiore
			sb.append("+");
			for (int j = 0; j < colonne; j++) {
				// Controllo per le celle ai bordi del tabellone
				if (i == 0 || i == righe - 1 || j == 0 || j == colonne - 1
						|| i == 1 || i == righe - 2 || j == 1 || j == colonne - 2) {
					sb.append("-".repeat(lunghezzaCella));
					sb.append("+");
				} else {
					sb.append(" ".repeat(lunghezzaCella + 1)); // Spazio per le celle centrali
				}
			}
			sb.append("\n");
		}

		return sb.toString();
	}

	// SAREBBE DA METTERE IN QUALCOSA LEGATO AL COLORE, NON IN TABELLONEIMPL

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
	 * Funzione per centrare il testo in una cella.
	 *
	 * @param testo          Il testo da centrare
	 * @param lunghezzaCella La lunghezza totale della cella in cui centrare il
	 *                       testo
	 * @return Il testo centrato all'interno della cella. Se il testo è più lungo
	 *         della cella, viene tronco
	 */
	public static String centraTesto(String testo, int lunghezzaCella) {
		int lunghezzaTesto = rimuoviAnsi(testo).length(); // Calcola la lunghezza effettiva senza i codici ANSI

		if (lunghezzaTesto >= lunghezzaCella) {
			// Se il testo è più lungo della cella, lo tronchiamo
			return rimuoviAnsi(testo).substring(0, lunghezzaCella - 1) + " ";
		}
		int spazi = (lunghezzaCella - lunghezzaTesto) / 2;
		return " ".repeat(spazi) + testo + " ".repeat(spazi + (lunghezzaCella - lunghezzaTesto) % 2);
	}
}
