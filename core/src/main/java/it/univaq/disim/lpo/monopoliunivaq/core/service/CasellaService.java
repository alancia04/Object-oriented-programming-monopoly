package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;

// Usata come Interface as a Marker
@FunctionalInterface
public interface CasellaService {
	
	public void azioni(Giocatore g);

}
