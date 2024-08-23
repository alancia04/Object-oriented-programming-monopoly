package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Probabilità;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CarteService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class ProbabilitàImpl implements CasellaService, CarteService <Probabilità>{

	@Override
	public void creaMazzo(Probabilità prob) {
		//crea la mappa da zero e alla fine fai setMappa
	}

	@Override
	public void azioni(Giocatore g, TabelloneSingleton t) {

	}

}
