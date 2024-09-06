package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class StazioniImpl extends CaselleProprietàImpl implements CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute Il prezzo
	 * base aumenta di 50 per ogni stazione aggiuntiva oltre la prima
	 * 
	 * @param g
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T stazione) {
		int numeroStazioniPossedute = g.getMyStazioni().size();
		// 1 stazione: +0
		int bonus = 50 * (numeroStazioniPossedute - 1); // 2 stazioni: +50
														// 3 stazioni: +100
														// ...
		for (Stazioni s : g.getMyStazioni())
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST + bonus);
		TastieraSingleton.aggiornaLog(String.format(
				"Con una combo di %d stazioni, ora le stazioni di %s ricevono un bonus di %d$ e il loro affitto ora vale %d$",
				g.getMyStazioni().size(), g.getNome(), bonus, stazione.getPrezzoPagamento()));
	}

}
