package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

public interface Colorato {
	//Modificati i colori in base alle esigenze del terminale 
	public static final String ROSSO = "\u001B[31m";
	public static final String ROSSO_CHIARO = "\u001B[91m";
	public static final String VERDE = "\u001B[32m";
	public static final String VERDE_CHIARO = "\u001B[92m";
	public static final String GIALLO = "\u001B[33m";
	public static final String GIALLO_CHIARO = "\u001B[93m";
	public static final String BLU = "\u001B[34m";
	public static final String BLU_CHIARO = "\u001B[94m";
	public static final String MAGENTA = "\u001B[35m";
	public static final String MAGENTA_CHIARO = "\u001B[95m";
	public static final String CIANO = "\u001B[36m";
	public static final String CIANO_CHIARO = "\u001B[96m";
	public static final String NERO_CHIARO = "\u001B[90m";
	public static final String BIANCO_CHIARO = "\u001B[97m";
	public static final String BIANCO = "\u001B[1;37m";
	public static final String RESET = "\u001B[0m";
	
	public Color getColor();
	
	public String getAnsiColor();
	
	public int getNumero();

}
