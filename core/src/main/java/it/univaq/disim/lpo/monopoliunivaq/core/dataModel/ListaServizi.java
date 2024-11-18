package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;


/**
 * Lista dei Servizi.
 */
public enum ListaServizi implements Colorato{
	
	// Associazione dei colori ai servizi	
	PSPlus(new Color(0)), 
	XboxGamePass(new Color(0)),
	NSwitchOnline(new Color(0));
	
	private final Color color;
	
	/**
     * Costruttore per l'enum ListaServizi.
     * 
     * @param color Colore associato al servizio
     */
	ListaServizi(Color c) {
		color = c;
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
	
}