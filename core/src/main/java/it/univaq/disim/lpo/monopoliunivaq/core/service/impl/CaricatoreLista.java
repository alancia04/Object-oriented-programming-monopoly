package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.FileErratoException;

/**
 * Classe che gestisce il caricamento di liste e mappe da file di testo.
 * Consente di associare colori alle stringhe caricate.
 * 
 */
public abstract class CaricatoreLista {
	
	/**
     * Costruttore predefinito della classe CaricatoreLista.
     * <p>
     * Inserito esclusivamente per Javadoc. 
     * Non ha parametri.
     * </p>
     */
    public CaricatoreLista() {
    	
    }
    
	/**
	 * Carica la lista dei nomi dei giocatori virtuali da un file di testo. Ogni
	 * riga rappresenta un giocatore.
	 * 
	 * @return La lista di nomi di giocatori virtuali.
	 */
	public static List<String> caricaGiocatoriVirtuali() {
		return caricaComponente("ListaNomiGiocatoriVirtuali.txt");
	}
	
	/**
	 * Carica la lista delle pedine da un file di testo. Ogni riga rappresenta una pedina.
	 * 
	 * @return La lista di nomi di giocatori virtuali.
	 */
	public static List<String> caricaPedine() {
		return caricaComponente("ListaPedine.txt");
	}

	/**
	 * Carica la mappa delle proprietà con i rispettivi colori associati da un file
	 * di testo. Ogni colore è associato a un gruppo di tre righe (proprietà).
	 * 
	 * @return La mappa dove le chiavi sono i colori e i valori sono le liste delle
	 *         proprietà corrispondenti.
	 */
	public static Map<String, List<String>> caricaProprieta() {
		return caricaMappaProprieta("ListaNomiProprieta.txt", Colorato.MAGENTA_CHIARO, Colorato.CIANO, Colorato.VERDE,
				Colorato.CIANO_CHIARO, Colorato.ROSSO, Colorato.GIALLO, Colorato.MAGENTA, Colorato.BLU_CHIARO,
				Colorato.BIANCO_CHIARO, Colorato.VERDE_CHIARO, Colorato.ROSSO_CHIARO, Colorato.GIALLO_CHIARO);
	}

	/**
	 * Carica la mappa delle terzine con i colori associati da un file di testo.
	 * Ogni riga è associata a un colore specifico in base all'ordine dei colori
	 * forniti.
	 * 
	 * @return La mappa dove le chiavi sono i colori e i valori sono le righe delle
	 *         terzine corrispondenti.
	 */
	public static Map<String, List<String>> caricaTerzine() {
		// Lista dei colori da associare alle righe
		String[] colori = { Colorato.MAGENTA_CHIARO, Colorato.CIANO, Colorato.VERDE, Colorato.CIANO_CHIARO,
				Colorato.ROSSO, Colorato.GIALLO, Colorato.MAGENTA, Colorato.BLU_CHIARO, Colorato.BIANCO_CHIARO,
				Colorato.VERDE_CHIARO, Colorato.ROSSO_CHIARO, Colorato.GIALLO_CHIARO };

		// Carica le righe dalla lista, associando ogni riga al suo colore
		List<String> righe = caricaComponente("ListaNomiTerzine.txt", colori);
		// Crea una mappa per associare ogni colore alle righe corrispondenti
		Map<String, List<String>> mappa = new LinkedHashMap<>();
		// Aggiunge ogni colore e le sue righe corrispondenti nella mappa
		for (int i = 0; i < colori.length; i++) {
			String colore = colori[i];
			if (i < righe.size()) {
				String riga = righe.get(i);
				mappa.put(colore, new ArrayList<>(List.of(riga)));
			}
		}

		return mappa;
	}

	/**
	 * Carica la lista dei nomi dei servizi da un file di testo. Ogni riga
	 * rappresenta un servizio e viene colorata con un colore specifico.
	 * 
	 * @return La lista di nomi di servizi.
	 */
	public static List<String> caricaServizi() {
		return caricaComponente("ListaNomiServizi.txt", Colorato.BLU);
	}

	/**
	 * Carica la lista dei nomi delle stazioni da un file di testo. Ogni riga
	 * rappresenta una stazione e viene colorata con un colore specifico.
	 * 
	 * @return La lista di nomi di stazioni.
	 */
	public static List<String> caricaStazioni() {
		return caricaComponente("ListaNomiStazioni.txt", Colorato.NERO_CHIARO);
	}

	/**
	 * Carica una mappa delle proprietà da un file di testo, associando ogni colore
	 * a un elenco di gruppi (terzine).
	 * 
	 * @param fileName Il nome del file da cui caricare le proprietà.
	 * @param colori   I colori da associare ai gruppi di proprietà.
	 * @return La mappa contenente i colori e le proprietà associate.
	 */
	private static Map<String, List<String>> caricaMappaProprieta(String fileName, String... colori) {
		Map<String, List<String>> mappaProprieta = new LinkedHashMap<>();
		ClassLoader classLoader = CaricatoreLista.class.getClassLoader();

		// Inizializza la mappa con i colori come chiavi e liste vuote come valori
		for (String colore : colori) {
			mappaProprieta.put(colore, new ArrayList<>());
		}

		try (InputStream inputStream = classLoader.getResourceAsStream(fileName);
				BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

			String riga;
			int contatoreColore = 0; // Indice per i colori
			int contatore = 0; // Contatore per gestire i gruppi (terzine)

			while ((riga = reader.readLine()) != null) {
				riga = riga.trim();
				// Ignora righe vuote e quelle che terminano con '*'
				if (!riga.isEmpty() && !riga.endsWith("*")) {
					// Ottieni il colore corrente
					String coloreCorrente = colori[contatoreColore];
					// Aggiungi la proprietà alla lista corrispondente al colore
					mappaProprieta.get(coloreCorrente).add(riga);
					// Aggiorna il contatore e cambia colore ogni 3 righe
					contatore++;
					if (contatore == 3) {
						contatore = 0;
						contatoreColore = (contatoreColore + 1) % colori.length;
					}
				}
			}
		} catch (IOException e) {
			System.out.println(" ! Errore nel caricamento dei file ! ");
			TerminaleSingleton.longSleep();
		}

		return mappaProprieta;
	}

	/**
	 * Carica una lista di stringhe da un file di testo. Può opzionalmente associare
	 * colori alle stringhe.
	 * 
	 * @param fileName Il nome del file da cui caricare le stringhe.
	 * @param colori   I colori da associare alle stringhe (opzionale).
	 * @return La lista di stringhe con o senza colori associati.
	 */
	private static List<String> caricaComponente(String fileName, String... colori) {
		List<String> lista = new ArrayList<>();
		ClassLoader classLoader = CaricatoreLista.class.getClassLoader();

		try (InputStream inputStream = classLoader.getResourceAsStream(fileName);
				BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

			String riga;
			int contatoreColore = 0; // Indice per i colori

			while ((riga = reader.readLine()) != null) {
				riga = riga.trim();
				// Ignora righe vuote e quelle che terminano con '*'
				if (!riga.isEmpty() && !riga.endsWith("*")) {
					// Se non ci sono colori, aggiunge semplicemente la riga
					if (colori.length == 0) {
						lista.add(riga);
					} else {
						// Usa il colore corrente
						String colore = colori[contatoreColore];
						lista.add(colore + riga + Colorato.RESET);
						// Cambia colore solo se ci sono più colori
						if (colori.length > 1) {
							contatoreColore = (contatoreColore + 1) % colori.length;
						}
					}
				}
			}
		} catch (IOException e) {
			System.out.println(" ! Errore nel caricamento dei file ! ");
			TerminaleSingleton.longSleep();
		}

		return lista;
	}
	
	/**
	 * Verifica che i file di configurazione contengano un numero sufficiente di
	 * righe per la partita corrente.
	 * 
	 * @param n Numero di proprietà richieste.
	 * @param v Numero di giocatori virtuali richiesti.
	 * @throws FileErratoException Se un file non contiene abbastanza righe.
	 */
	public static void testFile(int n, int v) throws FileErratoException {
		String riga;
		ClassLoader classLoader = CaricatoreLista.class.getClassLoader();
		// mappa che associa ad ogni file le entrate minime
		HashMap<String, Integer> map = new HashMap<>();
		map.put("ListaNomiGiocatoriVirtuali.txt", v);
		map.put("ListaNomiProprieta.txt", n * 6);
		map.put("ListaNomiServizi.txt", (n + 1) / 2);
		map.put("ListaNomiStazioni.txt", n);
		map.put("ListaNomiTerzine.txt", n);
		map.put("ListaPedine.txt", n);

		for (String entry : map.keySet()) {
			int numeroRighe = 0;

			try (InputStream inputStream = classLoader.getResourceAsStream(entry);
					BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
				while ((riga = br.readLine()) != null) {
					riga = riga.trim();
					// Ignora righe vuote e quelle che terminano con '*'
					if (!riga.isEmpty() && !riga.endsWith("*"))
						numeroRighe++;
				}
			} catch (IOException e) {
				System.out.println(" ! Errore nel caricamento dei file ! ");
			}

			if(numeroRighe < map.get(entry))
				throw new FileErratoException(String.format("\nIl file %s non ha abbastanza entrate per la partita corrente. \nEntrate mancanti: %d", entry, map.get(entry)-numeroRighe));
		}
	}

}