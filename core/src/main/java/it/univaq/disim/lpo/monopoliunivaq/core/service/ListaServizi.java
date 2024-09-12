package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;


/**
 * Lista dei Servizi.
 */
public enum ListaServizi{
	
	// Associazione dei colori ai servizi
	
	ACQUA(new Color(37,109,123)), // Blu acqua
	LUCE(new Color(37,109,123)),
	GAS(new Color(37,109,123));
	
	private final Color color;
	
	/**
     * Costruttore per l'enum ListaServizi.
     * 
     * @param color Colore associato al servizio
     */
	ListaServizi(Color color) {
		this.color = color;
	}
	
	/**
	 * Restituisce il colore associato al servizio
	 * 
	 * @return Colore del servizio
	 */
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore del servizio
	 * 
	 * @return Il codice ANSI per il colore del servizio, oppure reset se il colore non è riconosciuto
	 */
	public String getAnsiColor() {
		if (color.equals(new Color(37,109,123))) {
			return "\u001b[1m\u001b[38;5;6m"; // Codice ANSI per il blu acqua
		} else {
			return "\u001B[0m"; // Codice ANSI per il reset (nessun colore)
		}
	}
}