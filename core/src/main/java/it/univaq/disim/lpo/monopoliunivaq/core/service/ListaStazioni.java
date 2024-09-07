package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;
import java.util.Arrays;

/**
 * Lista dei nomi delle stazioni che possono essere presenti sul tabellone
 */
public enum ListaStazioni{

	// Associazione dei colori alle stazioni
	
	NORD(Color.BLACK),
	SUD(Color.BLACK),
	EST(Color.BLACK),
	OVEST(Color.BLACK),
	NORDOVEST(Color.BLACK),
	NORDEST(Color.BLACK);
	
	private final Color color;
	
	/**
     * Costruttore per l'enum ListaStazioni
     * 
     * @param color
     */
	ListaStazioni(Color color) {
		this.color = color;
	}
	
	/**
	 * Restituisce il colore associato alla stazione
	 * @return
	 */
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore della stazione
	 * @return
	 */
	public String getAnsiColor() {
		if (color.equals(Color.BLACK)) {
			return "\u001b[1m\u001B[30m"; // Codice ANSI per il nero
		} else {
			return "\u001B[0m"; // Codice ANSI per il reset (nessun colore)
		}
	}
	
	/**
     * Ottiene il colore associato alla stazione specificata.
     * 
     * @param nomeStazione Nome della stazione
     * @return Colore associato alla stazione, oppure null se la stazione non esiste
     */
    public static Color getColorByNome(String nomeStazione) {
        return Arrays.stream(ListaStazioni.values())
                     .filter(stazione -> stazione.name().equalsIgnoreCase(nomeStazione))
                     .map(ListaStazioni::getColor)
                     .findFirst()
                     .orElse(null);
    }

    /**
     * Ottiene il codice ANSI associato alla stazione specificata.
     * 
     * @param nomeStazione Nome della stazione
     * @return Codice ANSI per il colore della stazione, oppure reset se la stazione non esiste
     */
    public static String getAnsiColorByNome(String nomeStazione) {
        return Arrays.stream(ListaStazioni.values())
                     .filter(stazione -> stazione.name().equalsIgnoreCase(nomeStazione))
                     .map(ListaStazioni::getAnsiColor)
                     .findFirst()
                     .orElse("\u001B[0m"); // Codice ANSI per il reset (nessun colore)
    }
}

