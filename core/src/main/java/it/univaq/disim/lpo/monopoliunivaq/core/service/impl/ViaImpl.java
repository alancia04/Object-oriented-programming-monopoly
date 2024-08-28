package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class ViaImpl implements CasellaService{

	@Override
	public void azioni(Giocatore g, TabelloneImpl ti) {

		if (TabelloneSingleton.getIstanza().getVia().getPosizioneArrivo() < TabelloneSingleton.getIstanza().getVia().getPosizionePartenza()) {
			System.out.println(g.getNome() + " ha superato il Via!, Incassa 200$");
			GiocatoreImpl gi = new GiocatoreImpl();
			gi.incassa(g, 200);
		}

	}

}
