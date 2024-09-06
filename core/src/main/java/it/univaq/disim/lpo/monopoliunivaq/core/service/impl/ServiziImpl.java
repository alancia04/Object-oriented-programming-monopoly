package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ServiziImpl extends CaselleProprietàImpl implements CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti Il prezzo base
	 * aumenta di 50 per ogni servizio aggiuntiva oltre la prima
	 * 
	 * @param g
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T servizio) {
		int numeroServiziPosseduti = g.getMyServizi().size();
		// 1 servizio: +0
		int bonus = 10 * (numeroServiziPosseduti - 1); // 2 servizii: +10
														// 3 servizi: +20
														// ...
		for (Servizi s : g.getMyServizi())
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST + bonus);
		TastieraSingleton.aggiornaLog(String.format(
				"Con una combo di %d servizi, ora i servizi di %s ricevono un bonus di %d$ e il loro affitto ora vale %d$ moltiplicato per il risultato di un lancio di dado",
				g.getMyServizi().size(), g.getNome(), bonus, servizio.getPrezzoPagamento()));
	}

}
