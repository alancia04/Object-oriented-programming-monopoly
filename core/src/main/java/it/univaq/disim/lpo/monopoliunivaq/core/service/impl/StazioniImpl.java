package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class StazioniImpl implements CasellaService, CaselleProprietàService{

	/**
	 * 
	 */
	@Override
	public void controllaGruppo(Giocatore g, TabelloneImpl ti) {
	}

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute
	 * @param g
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {                                     
		int numeroStazioniPossedute = g.getMyStazioni().size();
		int nuovoPrezzo = 50* numeroStazioniPossedute; // Il prezzo di pagamento aumenta di 50 per ogni stazione posseduta
		
		for (Stazioni stazioni : g.getMyStazioni()) {
			stazioni.setPrezzoPagamento( stazioni.getPrezzoPagamento() + nuovoPrezzo);
		}
	}

	/**
	 * 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
		// SE SI PUò TOGLIERE IL CAST
		Stazioni stazioni = (Stazioni) ti.controllaPosizione(g);
		TastieraSingleton.aggiornaLog("\n"+g.getNome()+" è finito su "+stazioni);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare la stazione
		if (stazioni.getAcquistabile()) {
			System.out.println("\nVuoi comprare la stazione? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.prendiInput(0, 1);
			
			if (scelta == 0) {
				// Controlla se il giocatore ha abbastanza soldi per acquistare la stazione
				gi.conseguenzaAcquistoProprietà(g, stazioni);
			}
			else {
				TastieraSingleton.aggiornaLog(g.getNome()+" non ha acquistato la stazione. ");
			}
			
		} else {
			gi.paga(g, stazioni.getPrezzoPagamento(), partita); // Se la stazione non è acquistabile, il giocatore paga
		}
	}

}
