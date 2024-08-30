package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

public interface GiocatoreService{
	
	public void mosseTurno(Giocatore g, TabelloneImpl tab);
	public void vendiProprietà(Giocatore g, int costo);	//Parametro <T extends CasellaProprietà>???
	public void propostaScambio(Giocatore g);
	public void rispostaScambio(Giocatore g);
	
}
