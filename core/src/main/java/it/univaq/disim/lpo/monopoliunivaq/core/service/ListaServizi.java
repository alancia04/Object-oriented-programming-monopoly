package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;
import java.util.Arrays;

/**
 * Lista dei nomi dei servizi che possono essere presenti sul tabellone
 */
public enum ListaServizi{
	
	// Associazione dei colori ai servizi
	
	ACQUA(new Color(37,109,123)), // Blu acqua
	LUCE(new Color(37,109,123)),
	GAS(new Color(37,109,123));
	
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
    /**
     * Ottiene il colore associato al servizio specificato.
     * 
     * @param nomeServizio Nome del servizio
     * @return Colore associato al servizio, oppure null se il servizio non esiste
     */
    public static Color getColorByNome(String nomeServizio) {
        return Arrays.stream(ListaServizi.values())
                     .filter(servizio -> servizio.name().equalsIgnoreCase(nomeServizio))
                     .map(ListaServizi::getColor)
                     .findFirst()
                     .orElse(null);
    }

    /**
     * Ottiene il codice ANSI associato al servizio specificato.
     * 
     * @param nomeServizio Nome del servizio
     * @return Codice ANSI per il colore del servizio, oppure reset se il servizio non esiste
     */
    public static String getAnsiColorByNome(String nomeServizio) {
        return Arrays.stream(ListaServizi.values())
                     .filter(servizio -> servizio.name().equalsIgnoreCase(nomeServizio))
                     .map(ListaServizi::getAnsiColor)
                     .findFirst()
                     .orElse("\u001B[0m"); // Codice ANSI per il reset (nessun colore)
    }
}