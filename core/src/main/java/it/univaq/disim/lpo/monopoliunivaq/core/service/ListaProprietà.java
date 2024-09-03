package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista dei nomi delle proprietà che possono essere presenti sul tabellone,
 * ogni terzina è identificata da un colore
 */
public enum ListaProprietà {
		
	// Associazione dei colori alle Proprietà
	
	P1(new Color (128, 0, 128)), // Viola
	P2(new Color (128, 0, 128)), // Viola
	P3(new Color (128, 0, 128)), // Viola
	P4(Color.CYAN),
	P5(Color.CYAN),
	P6(Color.CYAN),
	P7(Color.GREEN),
	P8(Color.GREEN),
	P9(Color.GREEN),
	P10(new Color (255, 165, 0)), // Arancione
	P11(new Color (255, 165, 0)), // Arancione
	P12(new Color (255, 165, 0)), // Arancione
	P13(Color.RED),
	P14(Color.RED),
	P15(Color.RED),
	P16(new Color (184, 115, 51)), // Rame
	P17(new Color (184, 115, 51)), // Rame
	P18(new Color (184, 115, 51)), // Rame
	P19(Color.MAGENTA),
	P20(Color.MAGENTA),
	P21(Color.MAGENTA),
	P22(Color.BLUE),
	P23(Color.BLUE),
	P24(Color.BLUE),
	P25(new Color (255, 215, 0)), // Oro
	P26(new Color (255, 215, 0)), // Oro
	P27(new Color (255, 215, 0)), // Oro
	P28(new Color (255, 192, 203)), // Rosa
	P29(new Color (255, 192, 203)), // Rosa
	P30(new Color (255, 192, 203)), // Rosa
	P31(Color.GRAY), 
	P32(Color.GRAY), 
	P33(Color.GRAY), 
	P34(new Color (123, 27, 2)), // Granata     
	P35(new Color (123, 27, 2)), // Granata
	P36(new Color (123, 27, 2)); // Granata
	
	private final Color color;
	
	/**
     * Costruttore per l'enum ListaProprietà
     * 
     * @param color
     */
	ListaProprietà(Color color) {
		this.color = color;
	}
	
	/**
	 * Restituisce il colore associato alla proprietà
	 * @return
	 */
	public Color getColor() {
		return color;
	}
	
	// Metodo per ottenere il colore basato sul nome della proprietà
	public static Color getColorByName(String nomeProprieta) {
	    for (ListaProprietà lp : values()) {
	        if (lp.name().equals(nomeProprieta)) {
	            return lp.getColor();
				}
			}
			return null; // Colore non trovato
		}
	
	/**
	 * Restituisce il codice ANSI per il colore della proprietà
	 * @return
	 */
	public String getAnsiColor() {
		if (color.equals(Color.RED)) {
			return "\u001b[1m\u001b[38;5;196m"; // Codice ANSI per il rosso
		} else if (color.equals(new Color (184, 115, 51))) {
			return "\u001b[1m\u001b[38;5;215m"; // Codice ANSI per il rame
		} else if (color.equals(Color.BLUE)) {
			return "\u001b[1m\u001B[34m"; // Codice ANSI per il blu
		} else if (color.equals(Color.CYAN)) {
			return "\u001b[1m\u001B[38;5;51m"; // Codice ANSI per il ciano
		} else if (color.equals(Color.MAGENTA)) {
			return "\u001b[1m\u001B[38;5;13m"; // Codice ANSI per il magenta
		} else if (color.equals(new Color (255, 165, 0))) {
			return "\u001b[1m\u001B[38;5;208m"; // Codice ANSI per l'arancione
		} else if (color.equals(new Color (255, 215, 0))) {
			return "\u001b[1m\u001B[38;5;221m"; // Codice ANSI per l'oro
		} else if (color.equals(Color.GREEN)) {
			return "\u001b[1m\u001B[32m"; // Codice ANSI per il verde
		} else if (color.equals(Color.GRAY)) {
			return "\u001b[1m\u001B[38;5;243m"; // Codice ANSI per il grigio medio 
		} else if (color.equals(new Color (123, 27, 2))) {
			return "\u001b[1m\u001B[38;5;88m"; // Codice ANSI per il granata
		} else if (color.equals(new Color (255, 192, 203))) {
			return "\u001b[1m\u001B[38;5;225m"; // Codice ANSI per il rosa
		} else if (color.equals(new Color (128, 0, 128))) {
			return "\u001b[1m\u001B[38;5;177m"; // Codice ANSI per il viola
		} else {
			return "\u001B[0m"; // Codice ANSI per il reset (nessun colore)
		}
	}
}