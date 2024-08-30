package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

public interface CaselleProprietàService {
	
	public boolean controllaGruppo(Giocatore g, TabelloneImpl ti);
	public void aggiornaPrezzo(Giocatore g);

}
