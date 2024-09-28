package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

public interface Colorato {
	public static final String ROSSO = "\u001b[1m\u001b[38;5;196m";
	public static final String RAME = "\u001b[1m\u001b[38;5;215m";
	public static final String BLU = "\u001b[1m\u001B[34m";
	public static final String CIANO = "\u001b[1m\u001B[38;5;51m";
	public static final String MAGENTA = "\u001b[1m\u001B[38;5;13m";
	public static final String ARANCIONE = "\u001b[1m\u001B[38;5;208m";
	public static final String ORO = "\u001b[1m\u001B[38;5;221m";
	public static final String VERDE = "\u001b[1m\u001B[32m";
	public static final String GRIGIO = "\u001b[1m\u001B[38;5;243m";
	public static final String GRANATA = "\u001b[1m\u001B[38;5;88m";
	public static final String ROSA = "\u001b[1m\u001B[38;5;225m";
	public static final String VIOLA = "\u001b[1m\u001B[38;5;177m";
	public static final String NERO = "\u001b[1m\u001B[30m";
	public static final String BLU_ACQUA = "\u001b[1m\u001b[38;5;6m";
	public static final String BIANCO = "\u001B[1;97m";
	public static final String RESET = "\u001B[0m";
	
	public Color getColor();
	
	public String getAnsiColor();
	
	public int getNumero();

}
