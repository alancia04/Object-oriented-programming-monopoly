package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;

/**
 * Lista delle Stazioni. 
 */
public enum ListaStazioni implements Colorato{

	// Associazione dei colori alle stazioni
	
	NintendoSwitch(Color.BLACK),
	PlayStation5(Color.BLACK),
	XboxSeriesX(Color.BLACK),
	GameCube(Color.BLACK),
	Wii(Color.BLACK),
	GameBoyAdvance(Color.BLACK);
	
	private final Color color;
	
	/**
     * Costruttore dell'enum ListaStazioni.
     * 
     * @param color Colore associato alla stazione
     */
	ListaStazioni(Color c) {
		color = c;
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
			return Colorato.NERO_CHIARO; 
		} else {
			return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
		}
	}
	
}

