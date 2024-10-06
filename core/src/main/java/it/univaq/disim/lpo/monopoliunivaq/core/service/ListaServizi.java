package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;


/**
 * Lista dei Servizi.
 */
public enum ListaServizi implements Colorato{
	
	// Associazione dei colori ai servizi	
	ACQUA(new Color(0), 1), 
	LUCE(new Color(0), 2),
	GAS(new Color(0), 3);
	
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
		if (color.equals(new Color(0))) {
			return Colorato.BLU; 
		} else {
			return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
		}
	}
	
	@Override
	public int getNumero() {
		return numero;
	}
	
}