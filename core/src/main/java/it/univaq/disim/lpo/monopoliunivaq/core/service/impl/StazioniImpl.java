package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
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
		//int p =                                      // Prezzo iniziale della stazione (TabelloneSingleton)
		
		for (Stazioni stazioni : g.getMyStazioni()) {
			stazioni.setPrezzoPagamento( //p +
					nuovoPrezzo);
		}
	}

	/**
	 * 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti) {
		Stazioni stazioni = (Stazioni) ti.controllaPosizione(g);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare la stazione
		if (stazioni.getAcquistabile()) {
			System.out.println("Vuoi comprare la proprietà? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.getIstanza().leggiInteger();
			
			
			if (scelta == 0) {
				if (gi.controllaSoldi(g, stazioni.getPrezzoPagamento())) {
					gi.acquistaStazioni(g, stazioni); // Controllare che siano presenti nella classe GiocatoreImpl (Per Andrea)
				} else {
					System.out.println(g.getNome() + " non ha abbastanza soldi per acquistare " + stazioni.getNome());
				}
			}
		} else {
			gi.paga(g, stazioni.getPrezzoPagamento()); // Se la stazione non è acquistabile, il giocatore deve pagare
		}
			

	}

}
