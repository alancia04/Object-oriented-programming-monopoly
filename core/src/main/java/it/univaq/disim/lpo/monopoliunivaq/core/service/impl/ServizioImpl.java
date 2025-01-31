package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

/**
 * Implementazione del servizio per la casella "Servizio" nel gioco MonopoliUnivaq.
 * 
 */
public class ServizioImpl extends CasellaProprietaAbstractImpl<Servizio> implements CasellaProprietaService {

	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti dal giocatore. 
	 * Il moltiplicatore aumenta di 10 per ogni servizio aggiuntivo oltre il primo.
	 * 
	 * @param g        Il giocatore che possiede i servizi.
	 * @param servizio Un esempio di servizio per ottenere il prezzo aggiornato.
	 */
	@Override
	public <T extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, T servizio) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		int numeroServiziPosseduti = gi.getMyServizi(g).size();
		// Calcola il bonus in base al numero di servizi posseduti
		// 1 servizio: +0 // 2 servizii: +10 // 3 servizi: +20
		int bonus = 10 * (numeroServiziPosseduti - 1);
		
		// Aggiorna il prezzo di pagamento per ogni servizio posseduto
		for (Servizio s : gi.getMyServizi(g))
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST + bonus);
		// Aggiorna il log
		if (numeroServiziPosseduti >= 2)
			TerminaleSingleton.aggiornaLog(String.format(
					"\nCon una combo di %d unità, ora gli abbonamenti di %s ricevono un bonus di %d$. "
							+ "Il loro affitto ora vale %d$ x lancio dado",
					gi.getMyServizi(g).size(), g.getNome(), bonus, gi.getMyServizi(g).get(0).getPrezzoPagamento()));
		TerminaleSingleton.shortSleep();

		// Se la stazione passata è stata venduta, il prezzo torna quello originale
		if (servizio.getAcquistabile()) {
			servizio.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST);
		}
	}
}
