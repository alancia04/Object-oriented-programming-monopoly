package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;


/**
 * Lista dei Servizi.
 */
public enum ListaServizi implements Colorato{
	
	// Associazione dei colori ai servizi
	
	ACQUA(new Color(37,109,123), 1), // Blu acqua
	LUCE(new Color(37,109,123), 2),
	GAS(new Color(37,109,123), 3);
	
	private final Color color;
	private final int numero;
	
	/**
     * Costruttore per l'enum ListaServizi.
     * 
     * @param color Colore associato al servizio
     */
	ListaServizi(Color color, int numero) {
		this.color = color;
		this.numero = numero;
	}
	
	/**
	 * Restituisce il colore associato al servizio
	 * 
	 * @return Colore del servizio
	 */
	@Override
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore del servizio
	 * 
	 * @return Il codice ANSI per il colore del servizio, oppure reset se il colore non è riconosciuto
	 */
	@Override
	public String getAnsiColor() {
		if (color.equals(new Color(37,109,123))) {
			return "\u001b[1m\u001b[38;5;6m"; // Codice ANSI per il blu acqua
		} else {
			return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
		}
	}
	
	@Override
	public int getNumero() {
		return numero;
	}
	
}