package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class ViaImpl implements CasellaService{

	/**
	 * Verifica se il giocatore di turno è passato per il Via, se ciò
	 * è accaduto, il giocatore incassa 200$
	 */
	@Override
	public void azioni(Giocatore g, Gioco gioco) {
		Via via = gioco.getTabellone().getVia();
		if (via.getPosizioneArrivo() < via.getPosizionePartenza()) {
			System.out.println(String.format("\n%s ha superato il Via!", g.getNome()));
			GiocatoreImpl gi = new GiocatoreImpl();
			gi.incassa(g, 200);
		}

	}

}
