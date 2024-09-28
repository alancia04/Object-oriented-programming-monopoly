package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class StazioniImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute dal giocatore
	 * Il prezzo base aumenta di 50 per ogni stazione aggiuntivo oltre la prima
	 * 
	 * @param g        Il giocatore che possiede le stazioni
	 * @param stazione Un esempio di stazione per ottenere il prezzo aggiornato
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T stazione) {
		// DA CONTROLLARE
		if (g.getMyStazioni().contains(stazione)) {
			int numeroStazioniPossedute = g.getMyStazioni().size();
			// Calcola il bonus in base al numero di stazioni possedute
			// 1 stazioni: +0 // 2 stazioni: +50 // 3 stazioni: +100
			int bonus = 50 * (numeroStazioniPossedute - 1);

			// Aggiorna il prezzo di pagamento per ogni stazione posseduta
			for (Stazioni s : g.getMyStazioni())
				s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_STAZIONI_COST + bonus);
			// Aggiorna il log
			TastieraSingleton.aggiornaLog(String.format(
					"\nCon una combo di %d stazioni, ora le stazioni di %s ricevono un bonus di %d$. Il loro affitto ora vale %d$",
					g.getMyStazioni().size(), g.getNome(), bonus, g.getMyStazioni().get(0).getPrezzoPagamento()));
	
		}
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
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti = new TabelloneImpl();
		// Recupera la stazione sulla casella in cui si trova il giocatore
		Stazioni stazioni = (Stazioni) ti.controllaPosizione(g, gimpl);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), stazioni));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (stazioni.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println("\nVuoi comprare la stazione? \n0: Sì, 1: No");
				int scelta = TastieraSingleton.prendiInput(0, 1);

				if (scelta == 0) {
					gi.conseguenzaAcquistoProprietà(g, stazioni, gimpl);
				} else { // if(scelta == 1)
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			} else {
				// Gestione per giocatore virtuale
				// Se il giocatore virtuale ha almeno 2 stazioni o abbastanza soldi, acquista
				if (g.getPortafoglio() >= 300
						|| (g.getMyStazioni().size() >= 2 && g.getPortafoglio() >= stazioni.getPrezzoAcquisto())) {
					gi.conseguenzaAcquistoProprietà(g, stazioni, gimpl);
				} else {
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la stazione
			if (!g.getMyStazioni().contains(stazioni)) {
				Giocatore proprietario = CaselleProprietàImpl.trovaProprietario(stazioni, gimpl);
				TastieraSingleton
						.aggiornaLog(String.format("\nLa proprietà è posseduta da %s: %s deve pagare un affitto di %d$",
								proprietario.getNome(), g.getNome(), stazioni.getPrezzoPagamento()));
				try {
					gi.paga(g, stazioni.getPrezzoPagamento(), gimpl, false);
				} catch (SoldiInsufficientiException e) {
				}

				// Verifica che nè il giocator nè il proprietario siano in bancarotta
				if (gimpl.getGioco().getGiocatori().contains(proprietario)
						&& gimpl.getGioco().getGiocatori().contains(g)) {
					gi.incassa(proprietario, stazioni.getPrezzoPagamento());
				}
			} else {
				System.out.println("La stazione è già in tuo possesso");
			}
		}
	}
}
