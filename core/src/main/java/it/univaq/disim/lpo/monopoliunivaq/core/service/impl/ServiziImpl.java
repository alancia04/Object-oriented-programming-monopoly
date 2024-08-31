package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ServiziImpl implements CasellaService, CaselleProprietàService{

	/**
	 * 
	 */
	@Override
	public boolean controllaGruppo(Giocatore g, TabelloneImpl ti) {
		return false;
	}
	
	/**
	 * 
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {
		GiocatoreImpl gi = new GiocatoreImpl();
		int p = 150;                           // Prezzo di base del servizio (TabelloneSingleton)
		int nuovoPrezzo = 10* gi.lancioDadi(); // Il prezzo di pagamento (10) viene moltiplicato per il lancio del dado
		
		// Aggiorna il prezzo di pagamento per tutti i servizi posseduti
		for (Servizi servizi : g.getMyServizi()) {
			servizi.setPrezzoPagamento(p+nuovoPrezzo);
		}
		

	}

	/**
	 * 
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti) {
		Servizi servizi = (Servizi) ti.controllaPosizione(g);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare il servizio
		if (servizi.getAcquistabile()) {
			System.out.println("Vuoi comprare la proprietà? (0 = Sì, 1 0 No)");
			int scelta = TastieraSingleton.getIstanza().leggiInteger();
			
			
			if (scelta == 0) {
				if (gi.controllaSoldi(g, servizi.getPrezzoPagamento())) {
					gi.acquistaServizi(g, servizi); // Controllare che siano presenti nella classe GiocatoreImpl (Per Andrea)
				} else {
					System.out.println(g.getNome() + " non ha abbastanza soldi per acquistare " + servizi.getNome());
				}
			}
		} else {
			// Se il servizio non è acquistabile, il giocatore deve pagare
			gi.paga(g, servizi.getPrezzoPagamento());
		}
			

	}

}
