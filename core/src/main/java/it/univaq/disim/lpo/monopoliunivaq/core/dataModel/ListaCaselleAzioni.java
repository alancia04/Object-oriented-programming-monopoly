package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Lista delle caselle Azioni nel gioco MonopoliUnivaq. 
 */
public enum ListaCaselleAzioni{
	
	/**
	 * Casella "Via", il punto di partenza del gioco.
	 */
	VIA,
	
	/**
	 * Casella "Imprevisto", il giocatore pesca una carta Imprevisto.
	 */
	IMPREVISTO,
	
	/**
	 * Casella "Probabilità", il giocatore pesca una carta Probabilità.
	 */
	PROBABILITà,
	
	/**
	 * Casella "Tassa", il giocatore paga una tassa alla banca.
	 */
	TASSA,
	
	/**
	 * Casella "Prigione", il giocatore rimane bloccato per un numero di turni.
	 */
	PRIGIONE

}
