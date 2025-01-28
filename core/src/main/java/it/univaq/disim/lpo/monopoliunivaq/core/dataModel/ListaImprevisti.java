package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Lista delle carte Imprevisti nel gioco MonopoliUnivaq. 
 */
public enum ListaImprevisti {
	
	/**
	 * carta che manda il giocatore in prigione.
	 */
	VAIINPRIGIONE,
	
	/**
	 * Carta che fa avanzare il giocatore di 3 caselle nel tabellone.
	 */
	AVANTI3,
	
	/**
	 * Carta che fa retrocedere il giocatore di 3 caselle nel tabellone.
	 */
	DIETRO3,
	
	/**
	 * Carta che fa andare il giocatore al via (casella di partenza).
	 */
	VAIALVIA,
	
	/**
	 * Carta che impone al giocatore di pagare 40$ per ogni casa in suo possesso.
	 */
	PAGAPEROGNICASA,
	
	/**
	 * Carta che obbliga il giocatore ad acquistare una proprietà libera.
	 */
	COMPRAPROPRIETàLIBERA

}
