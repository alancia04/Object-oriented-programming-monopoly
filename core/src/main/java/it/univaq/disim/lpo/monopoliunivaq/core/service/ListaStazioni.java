package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista delle Stazioni. 
 */
public enum ListaStazioni implements Colorato{

	// Associazione dei colori alle stazioni
	
	NORD(Color.BLACK, 1),
	SUD(Color.BLACK, 2),
	EST(Color.BLACK, 3),
	OVEST(Color.BLACK, 4),
	NORDOVEST(Color.BLACK, 7),
	NORDEST(Color.BLACK, 6);
	
	private final Color color;
	private final int numero;
	
	/**
     * Costruttore dell'enum ListaStazioni.
     * 
     * @param color Colore associato alla stazione
     */
	ListaStazioni(Color color, int numero) {
		this.color = color;
		this.numero = numero;
	}
	
	/**
	 * Restituisce il colore associato alla stazione.
	 * 
	 * @return Colore della stazione
	 */
	@Override
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore della stazione.
	 * 
	 * @return  Codice ANSI del colore della stazione
	 */
	@Override
	public String getAnsiColor() {
		if (color.equals(Color.BLACK)) {
			return "\u001b[1m\u001B[30m"; // Codice ANSI per il nero
		} else {
			return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
		}
	}
	
	@Override
	public int getNumero() {
		return numero;
	}
	
}

