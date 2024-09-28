package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista delle Proprietà.
 * <p>
 * Ogni costante enum rappresenta una proprietà con un colore associato e un numero identificativo.
 * </p>
 * 
 */
public enum ListaProprietà implements Colorato{
	
	//Link codice ANSI (modificilo prima, per poterlo implementare nel progetto)
	//https://talyian.github.io/ansicolors/
	
	// Associazione dei colori alle Proprietà
	
	P1(new Color (128, 0, 128), 1), // Viola
	P2(new Color (128, 0, 128), 2), // Viola
	P3(new Color (128, 0, 128), 3), // Viola
	P4(Color.CYAN, 4) ,
	P5(Color.CYAN, 5),
	P6(Color.CYAN, 6),
	P7(Color.GREEN, 7),
	P8(Color.GREEN, 8),
	P9(Color.GREEN, 9),
	P10(new Color (255, 165, 0), 10), // Arancione
	P11(new Color (255, 165, 0), 11), // Arancione
	P12(new Color (255, 165, 0), 12), // Arancione
	P13(Color.RED, 13),
	P14(Color.RED, 14),
	P15(Color.RED, 15),
	P16(new Color (184, 115, 51), 16), // Rame
	P17(new Color (184, 115, 51), 17), // Rame
	P18(new Color (184, 115, 51), 18), // Rame
	P19(Color.MAGENTA, 19),
	P20(Color.MAGENTA, 20),
	P21(Color.MAGENTA, 21),
	P22(Color.BLUE, 22),
	P23(Color.BLUE, 23),
	P24(Color.BLUE, 24),
	P25(new Color (255, 215, 0), 25), // Oro
	P26(new Color (255, 215, 0), 26), // Oro
	P27(new Color (255, 215, 0), 27), // Oro
	P28(new Color (255, 192, 203), 28), // Rosa
	P29(new Color (255, 192, 203), 29), // Rosa
	P30(new Color (255, 192, 203), 30), // Rosa
	P31(Color.GRAY, 31), 
	P32(Color.GRAY, 32), 
	P33(Color.GRAY, 33), 
	P34(new Color (123, 27, 2), 34), // Granata     
	P35(new Color (123, 27, 2), 35), // Granata
	P36(new Color (123, 27, 2), 36); // Granata
	
	private final Color color;
	private final int numero;
	
    /**
     * Costruttore per l'enum ListaProprietà.
     * 
     * @param color Colore associato alla proprietà
     * @param numero Numero identificativo della proprietà
     */
	ListaProprietà(Color color, int numero) {
		this.color = color;
		this.numero =numero;
	}
	
	/**
	 * Restituisce il colore associato alla proprietà.
	 * 
	 * @return Colore della proprietà
	 */
	@Override
	public Color getColor() {
		return color;
	}
	
	/**
	 * Restituisce il codice ANSI per il colore della proprietà.
	 * 
	 * @return Il codice ANSI per il colore della proprietà, oppure reset se il colore non è riconosciuto
	 */
	@Override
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
			return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
		}
	}
	
	/**
	 * Restituisce il numero  associato alla proprietà.
	 * 
	 * @return Numero della proprietà
	 */
	@Override
	public int getNumero() {
		return numero;
	}
	
}