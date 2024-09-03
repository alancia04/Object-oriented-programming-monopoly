package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista dei nomi dei servizi che possono essere presenti sul tabellone
 */
public enum ListaServizi {
	
	// Associazione dei colori ai servizi
	
	Acqua(new Color(37,109,123)), // Blu acqua
	Luce(new Color(37,109,123)),
	Gas(new Color(37,109,123));
	
	private final Color color;
	
	/**
     * Costruttore per l'enum ListaServizi
     * 
     * @param color
     */
	ListaServizi(Color color) {
		this.color = color;
	}
	
	/**
	 * Restituisce il colore associato al servizio
	 * @return
	 */
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore del servizio
	 * @return
	 */
	public String getAnsiColor() {
		if (color.equals(new Color(37,109,123))) {
			return "\u001b[1m\u001b[38;5;6m"; // Codice ANSI per il blu acqua
		} else {
			return "\u001B[0m"; // Codice ANSI per il reset (nessun colore)
		}
	}
}