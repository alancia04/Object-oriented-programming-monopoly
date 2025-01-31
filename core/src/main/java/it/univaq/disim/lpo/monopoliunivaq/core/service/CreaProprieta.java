package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;

/**
 * Interfaccia usata per dare diverse implementazioni della creazione
 * di CaselleProprietà tramite lambda-expression.
 * 
 * @param <T> Tipo della proprietà da creare (Proprietà/Stazioni/Servizi)
 */
@FunctionalInterface
public interface CreaProprieta <T extends CasellaProprieta>{
	
	/**
	 * Metodo per la creazione di una proprietà da inserire nel Tabellone. 
	 * 
	 * @return La proprietà appena creata.
	 */
	public T crea();

}
