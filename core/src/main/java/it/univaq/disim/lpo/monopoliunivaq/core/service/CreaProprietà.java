package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;

@FunctionalInterface
public interface CreaProprietà <T extends CaselleProprietà>{
	
	public T crea();

}
