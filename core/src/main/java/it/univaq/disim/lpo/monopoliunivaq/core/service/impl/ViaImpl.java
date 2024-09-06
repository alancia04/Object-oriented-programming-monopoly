package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class ViaImpl implements CasellaService{

	/**
	 * Verifica se il giocatore di turno è passato per il Via, se ciò
	 * è accaduto, il giocatore incassa 200$
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		Via via=gimpl.getGioco().getTabellone().getVia();
		if (via.getPosizioneArrivo() < via.getPosizionePartenza()) {
			System.out.println(String.format("%s ha superato il Via!, incassa 200$", g.getNome()));
			GiocatoreImpl gi = new GiocatoreImpl();
			gi.incassa(g, 200);
		}

	}

}
