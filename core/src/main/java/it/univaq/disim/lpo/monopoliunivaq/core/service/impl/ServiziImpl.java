package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ServiziImpl implements CasellaService, CaselleProprietàService{

	/**
	 * 
	 * @param g
	 * @param ti
	 */
	@Override
	public void controllaGruppo(Giocatore g, TabelloneImpl ti) {
	}
	
	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti
	 * @param g
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {
		GiocatoreImpl gi = new GiocatoreImpl();
		int p = 150;                           // Prezzo di base del servizio (TabelloneSingleton)
		int nuovoPrezzo = 10* gi.lancioDadi(); // Il prezzo di pagamento (10) viene moltiplicato per il lancio del dado
		
		for (Servizi servizi : g.getMyServizi()) {
			servizi.setPrezzoPagamento(p+nuovoPrezzo);
		}
		

	}

	/**
	 * 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
		Servizi servizi = (Servizi) ti.controllaPosizione(g);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare il servizio
		if (servizi.getAcquistabile()) {
			System.out.println("Vuoi comprare la proprietà? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.getIstanza().leggiInteger();
			
			
			if (scelta == 0) {
				// Controlla se il giocatore ha abbastanza soldi per acquistare il servizio
				if (gi.controllaSoldi(g, servizi.getPrezzoPagamento())) {
					gi.acquistaServizi(g, servizi); // Controllare che siano presenti nella classe GiocatoreImpl (Per Andrea)
				} else {
					System.out.println(g.getNome() + " non ha abbastanza soldi per acquistare " + servizi.getNome());
				}
			}
		} else {
			gi.paga(g, servizi.getPrezzoPagamento(), partita); // Se il servizio non è acquistabile, il giocatore paga
			System.out.println(g.getNome() + " ha pagato " + servizi.getPrezzoPagamento() + " per l'utilizzo di " + servizi.getNome());
		}
			

	}

}
