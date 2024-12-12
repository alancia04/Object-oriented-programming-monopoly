package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 */
public class CaricatoreLista {
    
    /**
     * Carica la lista dei nomi dei giocatori virtuali da un file di testo.
     * 
     * @return Una lista di nomi di giocatori virtuali.
     */
    public static List<String> caricaGiocatoriVirtuali() {
        return caricaFile("ListaNomiGiocatoriVirtuali.txt");
    }

    /**
     * Carica la mappa delle proprietà con i rispettivi colori associati da un file di testo.
     * 
     * @return Una mappa dove le chiavi sono i colori e i valori sono le liste delle proprietà corrispondenti.
     */
    public static Map<String, List<String>> caricaProprieta() {
        return caricaMappaProprieta("ListaNomiProprieta.txt",
                Colorato.MAGENTA_CHIARO,
                Colorato.CIANO,
                Colorato.VERDE,
                Colorato.CIANO_CHIARO,
                Colorato.ROSSO,
                Colorato.GIALLO,
                Colorato.MAGENTA,
                Colorato.BLU_CHIARO,
                Colorato.BIANCO_CHIARO,
                Colorato.VERDE_CHIARO,
                Colorato.ROSSO_CHIARO,
                Colorato.GIALLO_CHIARO
        );
    }
    
    /**
     * Carica la mappa delle terzine con i colori associati da un file di testo.
     * Ogni terzina è associata a un colore specifico.
     * 
     * @return Una mappa dove le chiavi sono i colori e i valori sono le righe delle terzine.
     */
    public static Map<String, List<String>> caricaTerzine() {
        // Lista dei colori da associare alle righe
        String[] colori = {
            Colorato.MAGENTA_CHIARO,
            Colorato.CIANO,
            Colorato.VERDE,
            Colorato.CIANO_CHIARO,
            Colorato.ROSSO,
            Colorato.GIALLO,
            Colorato.MAGENTA,
            Colorato.BLU_CHIARO,
            Colorato.BIANCO_CHIARO,
            Colorato.VERDE_CHIARO,
            Colorato.ROSSO_CHIARO,
            Colorato.GIALLO_CHIARO
        };

        // Carica le righe dalla lista, associando ogni riga al suo colore
        List<String> righe = caricaColore("ListaNomiTerzine.txt", colori);

        // Crea una mappa per associare ogni colore alle righe corrispondenti
        Map<String, List<String>> mappa = new LinkedHashMap<>();
        
        // Aggiungi ogni colore e le sue righe corrispondenti nella mappa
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
     * Carica la lista dei nomi dei servizi da un file di testo.
     * 
     * @return Una lista di nomi di servizi.
     */
    public static List<String> caricaServizi() {
        return caricaColore("ListaNomiServizi.txt", 
                Colorato.BLU);
    }

    /**
     * Carica la lista dei nomi delle stazioni da un file di testo.
     * 
     * @return Una lista di nomi di stazioni.
     */
    public static List<String> caricaStazioni() {
        return caricaColore("ListaNomiStazioni.txt", 
                Colorato.NERO_CHIARO);
    }
    
    /**
     * Carica i dati da un file di testo e restituisce una lista di stringhe,
     * ignorando le righe vuote o quelle che terminano con '*'.
     * 
     * @param fileName Il nome del file da cui caricare i dati.
     * @return Una lista di stringhe lette dal file.
     */
    private static List<String> caricaFile(String fileName) {
        List<String> lista = new ArrayList<>();
        ClassLoader classLoader = CaricatoreLista.class.getClassLoader();

        try (InputStream inputStream = classLoader.getResourceAsStream(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Ignora le righe vuote e quelle che terminano con '*'
                if (!line.isEmpty() && !line.endsWith("*")) {
                    lista.add(line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }
    
    /**
     * Carica una mappa delle proprietà da un file di testo, associando ogni colore
     * ad un elenco di proprietà (3).
     * 
     * @param fileName Il nome del file da cui caricare le proprietà.
     * @param colori I colori da associare alle proprietà.
     * @return Una mappa di proprietà associate a colori.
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
            int contatore = 0;       // Contatore per gestire i gruppi (terzine)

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
        } catch (Exception e) {
            e.printStackTrace();
        }

        return mappaProprieta;
    }
    
    /**
     * Carica una lista di stringhe da un file di testo, associando a ciascuna stringa
     * un colore specificato. Se ci sono più colori, cambia il colore ad ogni nuova stringa.
     * 
     * @param fileName Il nome del file da cui caricare le stringhe.
     * @param colori I colori da associare alle stringhe.
     * @return Una lista di stringhe con i colori associati.
     */
    private static List<String> caricaColore(String fileName, String... colori) {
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
                    // Se c'è solo un colore, usalo sempre
                    String colore = colori.length == 1 ? colori[0] : colori[contatoreColore];
                    lista.add(colore + riga + Colorato.RESET);

                    // Cambia colore solo se ci sono più colori
                    if (colori.length > 1) {
                        contatoreColore = (contatoreColore + 1) % colori.length;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }
}