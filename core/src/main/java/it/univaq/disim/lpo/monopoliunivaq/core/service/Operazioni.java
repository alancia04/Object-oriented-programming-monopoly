package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;

public interface Operazioni {
	
	public void paga(Giocatore g, int costo);
	public void incassa(Giocatore g, int guadagno);

}
