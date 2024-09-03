package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class ViaImpl implements CasellaService{

	/**
	 * Verifica se il giocatore di turno è passato per il Via, se ciò
	 * è accaduto, il giocatore incassa 200$
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {

		if (TabelloneSingleton.getIstanza().getVia().getPosizioneArrivo() < TabelloneSingleton.getIstanza().getVia().getPosizionePartenza()) {
			System.out.println(g.getNome() + " ha superato il Via!, Incassa 200$");
			GiocatoreImpl gi = new GiocatoreImpl();
			gi.incassa(g, 200);
		}

	}

}
