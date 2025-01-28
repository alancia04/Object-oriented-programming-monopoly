package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CreaProprieta;

/**
 * Implementazione della logica del tabellone nel gioco MonopoliUnivaq.
 */
public class TabelloneImpl {

	/**
	 * Verifica su quale casella si trova il Giocatore passato come parametro,
	 * utilizzando la sua posizione.
	 * 
	 * @param <T>   Il tipo generico che estende {@link Casella}.
	 * @param g 	Giocatore del quale si vuole verificare la posizione.
	 * @param gioco	L'istanza del gioco corrente.
	 * @return Casella su cui si trova il giocatore.
	 */
	@SuppressWarnings("unchecked")
	public <T extends Casella> T controllaPosizione(Giocatore g, Gioco gioco) {
		return (T)gioco.getTabellone().getCorrispondenza().get(g.getPosizione());
	}

	/**
	 * Richiama il metodo azioni della casella su cui il giocatore è appena finito
	 * dopo uno spostamento.
	 * 
	 * @param <T> Il tipo generico che estende {@link Casella}.
	 * @param g     Giocatore.
	 * @param gioco L'istanza del gioco corrente.
	 */
	public <T extends Casella> void attivaCasella(Giocatore g, Gioco gioco) {
		T casella = controllaPosizione(g, gioco);
		@SuppressWarnings("unchecked")
		CasellaService<T> casellaImpl = (CasellaService<T>)CasellaServiceFactory.getCasellaService(casella.getClass());
		
		casellaImpl.azioni(casella, g, gioco);
	}

	/**
	 * Crea dinamicamente il tabellone del gioco in base al numero di giocatori.
	 * <p>
	 * Il tabellone viene costruito in modo che il numero di caselle e proprietà presenti 
	 * nel gioco aumenti con l'aumentare dei giocatori. Le proprietà, le stazioni e i servizi
	 * sono distribuiti dinamicamente, con prezzi crescenti e con una disposizione specifica
	 * delle caselle.
	 * </p>
	 * <p>
	 * La distribuzione delle caselle avviene in modo che il tabellone sia sempre di dimensioni 
	 * appropriate, con una forma rettangolare per un numero pari di caselle, e con un numero 
	 * appropriato di proprietà, stazioni e servizi per ogni giocatore.
	 * </p>
	 * 
	 * @param n 	Numero di giocatori.
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void creaTabellone(int n, Gioco gioco) {
		TabelloneSingleton tabellone = gioco.getTabellone();
		// Carica la mappa delle proprietà con colori
		Map<String, List<String>> mappaProprieta = CaricatoreLista.caricaProprieta();
		Iterator<String> it = mappaProprieta.keySet().iterator();

		// Si aggiungono 2 terzine per ogni giocatore; il controllo se esistono gli elementi
		// nell'iteratore viene fatto all'inizio verificando se ci sono abbastanza
		// nomi nel file di testo
		for (int i = 0; i < n*2; i++) {
			String colore = it.next();
		    List<String> proprietaList = mappaProprieta.get(colore);
		    int fattore = i + 1; // Fattore per determinare i prezzi

		    // Aggiungi le proprietà per ogni giocatore
		    for (String nomeProprieta : proprietaList) {

		        // Aggiungi la proprietà al tabellone
		        tabellone.getListaProprieta().add(creaProprieta(() -> new Proprieta(
		                nomeProprieta, 
		                TabelloneSingleton.PREZZO_ACQUISTO_COST * fattore, 
		                TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore,
		                TabelloneSingleton.PREZZO_CASA_COST // Per far aumentare più lentamente il prezzo delle case
		                + TabelloneSingleton.PREZZO_ACQUISTO_COST * (fattore - 1), 
		                TabelloneSingleton.PREZZO_PAGAMENTO_PROPRIETà_COST * fattore, colore
		                // L'affitto base di una proprietà è il suo affitto iniziale
		        		)));
		    }
		}

	    List<String> stazioni = CaricatoreLista.caricaStazioni();
	    for (int i = 0; i < n; i++) { // Per ogni giocatore aggiungo 1 stazione
	        if (i < stazioni.size()) {
	            String nomeStazione = stazioni.get(i); // Ottieni il nome della stazione
	            tabellone.getListaStazioni()
	                    .add(creaProprieta(() -> new Stazione(nomeStazione,
	                            TabelloneSingleton.PREZZO_STAZIONE_COST, TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST)));
	        }
	    }

	    List<String> servizi = CaricatoreLista.caricaServizi();
	    for (int i = 0; i < (n + 1) / 2; i++) { // Ogni 2 giocatori aggiungo 1 servizio
	        if (i < servizi.size()) {
	            String nomeServizio = servizi.get(i); // Ottieni il nome del servizio
	            tabellone.getListaServizi()
	                    .add(creaProprieta(() -> new Servizio(nomeServizio,
	                            TabelloneSingleton.PREZZO_SERVIZI_COST, TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST)));
	        }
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
				tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprieta().get(iProprietà++));
			}

			tabellone.getCorrispondenza().put(indice++, tabellone.getProbabilita());

			tabellone.getCorrispondenza().put(indice++, tabellone.getListaStazioni().get(iStazioni++));

			for (int j = 0; j < 3; j++) {
				tabellone.getCorrispondenza().put(indice++, tabellone.getListaProprieta().get(iProprietà++));
			}

			if (i % 2 == 0) {
				tabellone.getCorrispondenza().put(indice++, tabellone.getImprevisti());
				tabellone.getCorrispondenza().put(indice++, tabellone.getListaServizi().get(iServizi++));
				tabellone.getCorrispondenza().put(indice++, tabellone.getPrigioni());
			} else
				tabellone.getCorrispondenza().put(indice++, tabellone.getTasse());

		}
	}

	/**
	 * Metodo per la creazione delle proprietà.
	 * 
	 * @param <T> Il tipo generico che estende {@link CasellaProprieta}.
	 * @param cP  Metodo per la creazione della proprietà (tramite
	 *            lambda-expression).
	 * @return Proprietà creata.
	 */
	public <T extends CasellaProprieta> T creaProprieta(CreaProprieta<T> cP) {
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
	 * @param gioco	L'istanza del gioco corrente.
	 * @return Una stringa che rappresenta il tabellone.
	 */
	public String stampaTabellone(Gioco gioco) {

		HashMap<Integer, Casella> listaCaselle = gioco.getTabellone().getCorrispondenza();
		int lunghezzaTab = listaCaselle.size();
		final int lunghezzaCella = 15; // Lunghezza di una cella ridotta
		final int colonne = 9; // Spazio massimo per il terminale di Maven
		int righe = (lunghezzaTab - (colonne - 2) * 2) / 2 + 4; // 4 righe per includere i bordi e i lati superiore e
																// inferiore

		// Creazione della matrice per il tabellone
		String[][] tabArray = new String[righe][colonne];
		int indice = 0;
		// Mappa posizione-giocatore
		HashMap<Integer, List<Giocatore>> posGiocatori = new HashMap<>();
		for (Giocatore g : gioco.getGiocatori()) {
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
		for (int j = 0; j < colonne; j++) {
			if (tabArray[0][j] != null)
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
		for (int i = 0; i < righe; i++) {
			if (tabArray[i][colonne - 1] != null)
				tabArray[i][colonne - 1] = tabArray[i][colonne - 1]
						+ " ".repeat(lunghezzaCella - tabArray[i][colonne - 1].length());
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
		for (int j = 0; j < colonne; j++) {
			if (tabArray[righe - 1][j] != null)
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
		for (int i = 0; i < righe; i++) {
			if (tabArray[i][0] != null)
				tabArray[i][0] = " ".repeat(lunghezzaCella - tabArray[i][0].length()) + tabArray[i][0];
		}

		// Stampa del tabellone
		StringBuilder sb = new StringBuilder();
		sb.append("\nTabellone: ----->\n");

		sb.append("\n");

		// Stampa celle
		for (int i = 0; i < righe; i++) {

			sb.append(" ");
			for (int j = 0; j < colonne; j++) {
				if (i <= 1 || i == righe - 1 || i == righe - 2 || j <= 1 || j == colonne - 1 || j == colonne - 2
						|| j == colonne - 3) {
					if (tabArray[i][j] == null) {

						if (j != colonne - 1)
							sb.append(" ".repeat(lunghezzaCella) + "|");
						else
							sb.append(" ".repeat(lunghezzaCella));

					} else {
						sb.append(tabArray[i][j] + "|");
					}
				} else
					sb.append(" ".repeat(lunghezzaCella + 1)); // Spazio per le celle centrali
			}
			sb.append("\n");

			// Riga inferiore
			if (i < righe - 1) {  // Evita l'ultima riga
			    sb.append("+");
			    for (int j = 0; j < colonne; j++) {
			            if (i <= 1 || i == righe - 2 || i == righe - 3 || j <= 1 || j == colonne - 1 || j == colonne - 2) {
			                if (i != 0 && i != 1 && i != righe - 1 && i != righe - 2 && i != righe - 3 && j != 0 && j != 1 && j != colonne - 1) {
			                    sb.append(" ".repeat(4));
			                    sb.append("+");
			                }
			                sb.append("-".repeat(lunghezzaCella));
			                sb.append("+");
			            } else {
			                sb.append(" ".repeat(lunghezzaCella));  // Spazio per le celle centrali
			            }
			        }
			    }
			    sb.append("\n");
			}

		return sb.toString();
	}

	/**
	 * Funzione per rimuovere i codici ANSI (colori) dal testo.
	 *
	 * @param testo Il testo da cui rimuovere i codici ANSI.
	 * @return Il testo senza codici ANSI.
	 */
	public static String rimuoviAnsi(String testo) {
		return testo.replaceAll("\\e\\[[;\\d]*m", ""); // Rimuove i codici ANSI
	}

	/**
	 * Funzione per centrare il testo in una cella.
	 *
	 * @param testo          Il testo da centrare.
	 * @param lunghezzaCella La lunghezza totale della cella in cui centrare il
	 *                       testo.
	 * @return Il testo centrato all'interno della cella. Se il testo è più lungo
	 *         della cella, viene tronco.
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
	
	// Dado

	/**
	* Questo metodo lancia un dado.
	* 
	* @return Il valore del dado.
	*/
	public int lancioDadi() {
		UniformRandomProvider dado = RandomSource.WELL_1024_A.create();
		return dado.nextInt(6) + 1;
	}

	/**
	* Questo metodo controlla se 2 dadi sono uguali (hanno lo stesso numero).
	* 
	* @param dado1	Il primo dado lanciato.
	* @param dado2	Il secondo dado lanciato.
	* @return True se i 2 dadi hanno lo stesso valore, false altrimenti.
	*/
	public boolean controllaDadi(int dado1, int dado2) {
		return (dado1 == dado2);
	}
	
}