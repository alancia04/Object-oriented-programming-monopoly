package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Lista delle carte Probabilità nel gioco MonopoliUnivaq.
 */
public enum ListaProbabilita {
	
	/**
	 * Carta che impone al giocatore di pagare 50$.
	 */
	PAGA50,
	
	/**
	 * Carta che fa guadagnare al giocatore 50$.
	 */
	GUADAGNA50,
	
	/**
	 * Carta che impone al giocatore di pagare 100$.
	 */
	PAGA100,
	
	/**
	 * Carta che fa guadagnare al giocatore 100$.
	 */
	GUADAGNA100,
	
	/**
	 * Carta che sposta il giocatore verso una proprietà scelta casualmente.
	 */
	VAIAPROPRIETàRANDOM,
	
	/**
	 * Carta che fa andare il giocatore verso l'ultima proprietà del tabellone.
	 */
	VAIALLULTIMAPROPRIETà

}
