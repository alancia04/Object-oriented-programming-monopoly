package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ProprietàImpl implements CasellaService, CaselleProprietàService {

	@Override
	public void controllaGruppo() {

	}
	// Forse questi due sarebbero da mettere in CaselleProprietàImpl che sarà
	// super-classe di ServiziImpl, StazioniImpl e ProprietàImpl, perché
	// questi 2 metodi funzionano allo stesso modo per tutti e 3, ma
	// dipende come lo implementiamo
	@Override
	public void aggiornaPrezzo() {

	}

	@Override
	public void azioni(Giocatore g, TabelloneSingleton t) {

	}
	
	// E' il setter?
	public void aggiornaNumCase(int a) {
		
	}

}
