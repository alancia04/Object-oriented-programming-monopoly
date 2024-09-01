package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista dei nomi delle proprietà che possono essere presenti sul tabellone,
 * ogni terzina è identificata da un colore
 */
public enum ListaProprietà {
	
	    // Definizione dei colori con le loro coordinate RGB
		ORANGE(new Color (255, 165, 0)),
		PINK(new Color (255, 192, 203)),
		VIOLA(new Color (128, 0, 128)),
		GRANATA(new Color (123, 27, 2)),
		
		// Associazione dei colori alle Proprietà
		P1(VIOLA.getColor()),
		P2(VIOLA.getColor()),
		P3(VIOLA.getColor()),
		P4(Color.CYAN),
		P5(Color.CYAN),
		P6(Color.CYAN),
		P7(Color.GREEN),
		P8(Color.GREEN),
		P9(Color.GREEN),
		P10(ORANGE.getColor()),
		P11(ORANGE.getColor()),
		P12(ORANGE.getColor()),
		P13(Color.RED),
		P14(Color.RED),
		P15(Color.RED),
		P16(Color.YELLOW),
		P17(Color.YELLOW),
		P18(Color.YELLOW),
		P19(Color.MAGENTA),
		P20(Color.MAGENTA),
		P21(Color.MAGENTA),
		P22(Color.BLUE),
		P23(Color.BLUE),
		P24(Color.BLUE),
		P25(Color.WHITE),
		P26(Color.WHITE),
		P27(Color.WHITE),
		P28(PINK.getColor()),
		P29(PINK.getColor()),
		P30(PINK.getColor()),
		P31(Color.GRAY), 
		P32(Color.GRAY), 
		P33(Color.GRAY), 
		P34(GRANATA.getColor()),      
		P35(GRANATA.getColor()),
		P36(GRANATA.getColor());

		private final Color color;
		
		ListaProprietà(Color color) {
			this.color = color;
		}
		public Color getColor() {
			return color;
		}
		/**
		 * Metodo per ottenere il codice ANSI del colore
		 */
		public String getAnsiColor() {
			if (color.equals(Color.RED)) {
				return "\u001b[38;5;196m"; // Codice ANSI per il rosso
			} else if (color.equals(Color.WHITE)) {
				return "\u001b[37m"; // Codice ANSI per il bianco
			} else if (color.equals(Color.BLUE)) {
				return "\u001B[34m"; // Codice ANSI per il blu
			} else if (color.equals(Color.CYAN)) {
				return "\u001B[38;5;51m"; // Codice ANSI per il ciano
			} else if (color.equals(Color.MAGENTA)) {
				return "\u001B[38;5;13m"; // Codice ANSI per il magenta
			} else if (color.equals(ORANGE.getColor())) {
				return "\u001B[38;5;208m"; // Codice ANSI per l'arancione
			} else if (color.equals(Color.YELLOW)) {
				return "\u001B[33m"; // Codice ANSI per il giallo
			} else if (color.equals(Color.GREEN)) {
				return "\u001B[32m"; // Codice ANSI per il verde
			} else if (color.equals(Color.GRAY)) {
				return "\u001B[38;5;243m"; // Codice ANSI per il grigio medio 
			} else if (color.equals(GRANATA.getColor())) {
				return "\u001B[38;5;88m"; // Codice ANSI per il granata
			} else if (color.equals(PINK.getColor())) {
				return "\u001B[38;5;225m"; // Codice ANSI per il rosa
			} else if (color.equals(VIOLA.getColor())) {
				return "\u001B[38;5;177m"; // Codice ANSI per il viola
			} else {
				return "\u001B[0m"; // Codice ANSI per il reset (nessun colore)
			}
		}
	}