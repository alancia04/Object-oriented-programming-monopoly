package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;

/**
 * Interfaccia usata per dare diverse implementazioni dell'attivazione
 * di una carta tramite lambda-expression.
 */
@FunctionalInterface
public interface EseguiCarta {
	
	/**
	 * Attiva la carta pescata
	 * 
	 * @param g Giocatore che ha pescato la carta
	 */
	public void eseguiCarta(Giocatore g);

}
