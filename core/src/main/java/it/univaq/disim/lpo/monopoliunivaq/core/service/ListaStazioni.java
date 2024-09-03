package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista dei nomi delle stazioni che possono essere presenti sul tabellone
 */
public enum ListaStazioni {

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
}
