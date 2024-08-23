package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class PrigioniImpl implements CasellaService {

	@Override
	public void azioni(Giocatore g, TabelloneSingleton t) {

	}

	public void esciPrigione(Giocatore g) {
		
	}
	
	public boolean controllaTurno(Giocatore g) {
		return false;
	}
	
}
