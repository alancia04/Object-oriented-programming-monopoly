package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class StazioneImpl extends CasellaProprietaAbstractImpl<Stazione> implements CasellaProprietaService {

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute dal giocatore
	 * Il prezzo base aumenta di 50 per ogni stazione aggiuntivo oltre la prima
	 * 
	 * @param g        Il giocatore che possiede le stazioni
	 * @param stazione Un esempio di stazione per ottenere il prezzo aggiornato
	 */
	@Override
	public <T extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, T stazione) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		int numeroStazioniPossedute = gi.getMyStazioni(g).size();
		// Calcola il bonus in base al numero di stazioni possedute
		// 1 stazioni: +0 // 2 stazioni: +50 // 3 stazioni: +100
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

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Stazioni"
	 * 
	 * @param g     Il gioctore che si trova sulla stazione
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	/*@Override
	public void azioni(Giocatore g, Gioco gioco) {
		TabelloneImpl ti = new TabelloneImpl();
		// Recupera la stazione sulla casella in cui si trova il giocatore
		Stazioni stazioni = (Stazioni) ti.controllaPosizione(g, gioco);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), stazioni));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (stazioni.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println(String.format("\nVuoi comprare la stazione? (Hai %d$)\n0: Sì \n1: No", g.getPortafoglio()));
				int scelta = TastieraSingleton.prendiInput(0, 1);

				if (scelta == 0) {
					gi.conseguenzaAcquistoProprietà(g, stazioni, gioco);
				} else { // if(scelta == 1)
					TastieraSingleton.aggiornaLog(String.format("\n%s non ha acquistato la proprietà", g.getNome()));
				}
			} else {
				// Gestione per giocatore virtuale
				// Se il giocatore virtuale ha abbastanza soldi in più, acquista
				if (gi.controlloSoldi(g, stazioni.getPrezzoAcquisto() + 100)) {
					gi.conseguenzaAcquistoProprietà(g, stazioni, gioco);
				} else {
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la stazione
			if (!g.getMyStazioni().contains(stazioni)) {
				Giocatore proprietario = trovaProprietario(stazioni, gioco);
				TastieraSingleton
						.aggiornaLog(String.format("\nLa proprietà è posseduta da %s: %s deve pagare un affitto di %d$",
								proprietario.getNome(), g.getNome(), stazioni.getPrezzoPagamento()));
				try {
					gi.paga(g, stazioni.getPrezzoPagamento(), false, gioco);
				} catch (SoldiInsufficientiException e) {
				}

				// Verifica che nè il giocator nè il proprietario siano in bancarotta
				if (gioco.getGiocatori().contains(proprietario)
						&& gioco.getGiocatori().contains(g)) {
					gi.incassa(proprietario, stazioni.getPrezzoPagamento());
				}
			} else {
				System.out.println("La stazione è già in tuo possesso");
			}
		}
	}*/
}
