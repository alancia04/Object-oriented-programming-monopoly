package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;

@FunctionalInterface
public interface EseguiCarta {
	
	public void eseguiCarta(Giocatore g, TabelloneSingleton tab);

}
