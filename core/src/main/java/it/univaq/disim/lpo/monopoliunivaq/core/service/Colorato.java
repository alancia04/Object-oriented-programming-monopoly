package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

public interface Colorato {
	
	public static final String RESET = "\u001B[0m";
	
	public Color getColor();
	
	public String getAnsiColor();
	
	public int getNumero();

}
