package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class PrigioniImpl implements CasellaService{

	/**
	 * 
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti) {

	}

	/**
	 * 
	 * @param g
	 */
	public void esciPrigione(Giocatore g) {
		
	}
	
	/**
	 * 
	 * @param g
	 * @return
	 */
	public boolean controllaTurno(Giocatore g) {
		return false;
	}
	
}
