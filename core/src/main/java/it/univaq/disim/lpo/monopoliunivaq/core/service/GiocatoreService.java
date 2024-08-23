package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;

public interface GiocatoreService{
	
	public void mosseTurno(Giocatore g);
	public void vendiProprietà();	//Parametro <T extends CasellaProprietà>???
	public void propostaScambio(Giocatore g);
	public void rispostaScambio(Giocatore g);
	
}
