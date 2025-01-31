package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

/**
 * Implementazione del servizio per la casella "Stazione" nel gioco MonopoliUnivaq.
 * 
 */
public class StazioneImpl extends CasellaProprietaAbstractImpl<Stazione> implements CasellaProprietaService {

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute dal giocatore. 
	 * Il prezzo base aumenta di 50 per ogni stazione aggiuntivo oltre la prima.
	 * 
	 * @param g        Il giocatore che possiede le stazioni.
	 * @param stazione Un esempio di stazione per ottenere il prezzo aggiornato.
	 */
	@Override
	public <T extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, T stazione) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		int numeroStazioniPossedute = gi.getMyStazioni(g).size();
		// Calcola il bonus in base al numero di stazioni possedute
		// 1 stazione: +0 // 2 stazioni: +50 // 3 stazioni: +100
		int bonus = 50 * (numeroStazioniPossedute - 1);

		// Aggiorna il prezzo di pagamento per ogni stazione posseduta
		for (Stazione s : gi.getMyStazioni(g))
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST + bonus);
		// Aggiorna il log
		if (numeroStazioniPossedute >= 2)
			TerminaleSingleton.aggiornaLog(String.format(
					"\nCon una combo di %d unità, ora le consoles di %s ricevono un bonus di %d$. Il loro affitto ora vale %d$",
					gi.getMyStazioni(g).size(), g.getNome(), bonus, gi.getMyStazioni(g).get(0).getPrezzoPagamento()));
		TerminaleSingleton.shortSleep();

		// Se la stazione passata è stata venduta, il prezzo torna quello originale
		if (stazione.getAcquistabile()) {
			stazione.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST);
		}
	}
}
