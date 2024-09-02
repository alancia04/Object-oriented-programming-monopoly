package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class StazioniImpl implements CasellaService, CaselleProprietàService{

	/**
	 * 
	 * @param g
	 * @param ti
	 * @param return
	 */
	@Override
	public boolean controllaGruppo(Giocatore g, TabelloneImpl ti) {
		return false;
	}

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute
	 * Il prezzo base aumenta di 50 per ogni stazione aggiuntiva oltre la prima
	 * @param g
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {                                     
		int numeroStazioniPossedute = g.getMyStazioni().size();
		
		// Verifica se il giocatore possiede almeno due stazioni
		if (numeroStazioniPossedute > 1){ 
			int nuovoPrezzo = 50* (numeroStazioniPossedute -1); // Calcola il nuovo incremento del prezzo per ogni stazione aggiuntiva oltre la prima
			
			// Aggiorna il prezzo di pagamento per ogni stazione posseduta
			for (Stazioni stazioni : g.getMyStazioni()) {
				// Aggiunge un incremento al prezzo di base della stazione
				stazioni.setPrezzoPagamento(stazioni.getPrezzoPagamento() + nuovoPrezzo);
			}
		}
	}

	/**
	 * Metodo che viene eseguito quando un giocatore passa su una stazione acquistabile 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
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
				gi.conseguenzaAcquistoProprietà(g, stazioni, partita);
			}
		} else {
			gi.paga(g, stazioni.getPrezzoPagamento(), partita); // Se la stazione non è acquistabile, il giocatore paga
		}
	}

}
