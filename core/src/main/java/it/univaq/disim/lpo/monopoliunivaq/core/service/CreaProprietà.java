package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;

/**
 * Interfaccia usata per dare diverse implementazioni della creazione
 * di CaselleProprietà tramite lambda-expression.
 * 
 * @param <T> Tipo della proprietà da creare (Proprietà/Stazioni/Servizi)
 */
@FunctionalInterface
public interface CreaProprietà <T extends CaselleProprietà>{
	
	/**
	 * Metodo per la creazione di una prorpietà.
	 * 
	 * @return Proprietà appena creata
	 */
	public T crea();

}
