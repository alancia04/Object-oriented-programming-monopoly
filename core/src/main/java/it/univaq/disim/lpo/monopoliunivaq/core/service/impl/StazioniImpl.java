package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class StazioniImpl implements CasellaService, CaselleProprietàService{

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute
	 * Il prezzo base aumenta di 50 per ogni stazione aggiuntiva oltre la prima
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
		TastieraSingleton.aggiornaLog("Con una combo di " + g.getMyStazioni().size() + " stazioni, ora le stazioni di " + g.getNome() + " ricevono un bonus di " + bonus + "$ e il loro affitto ora vale " + stazione.getPrezzoPagamento() + "$");
	}


	/**
	 * Metodo che viene eseguito quando un giocatore passa su una stazione acquistabile 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {
		// SE SI PUò TOGLIERE IL CAST
		Stazioni stazioni = (Stazioni) ti.controllaPosizione(g);
		TastieraSingleton.aggiornaLog("\n"+g.getNome()+" è finito su "+stazioni);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Verifica se la stazione è acquistabile
		if (stazioni.getAcquistabile()) {
			System.out.println("\nVuoi comprare la stazione? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.prendiInput(0, 1);
			
			if (scelta == 0) {
				// Applica le conseguenze dell'acquisto, inclusa la deduzione del denaro e l'assegnazione della stazione
				gi.conseguenzaAcquistoProprietà(g, stazioni, gimpl);
			}
		} else {
			gi.paga(g, stazioni.getPrezzoPagamento(), gimpl); // Se la stazione non è acquistabile, il giocatore paga
		}
	}

}
