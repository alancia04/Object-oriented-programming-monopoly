package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ServiziImpl implements CasellaService, CaselleProprietàService{
	
	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti
	 * Il prezzo base aumenta di 50 per ogni servizio aggiuntiva oltre la prima
	 * @param g
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T servizio) {
		int numeroServiziPosseduti = g.getMyServizi().size();
														// 1 servizio: +0
		int bonus = 10 * (numeroServiziPosseduti - 1); 	// 2 servizii: +10
														// 3 servizi: +20
														// ...
		for (Servizi s : g.getMyServizi())
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST + bonus);
		TastieraSingleton.aggiornaLog("Con una combo di " + g.getMyServizi().size() + " servizi, ora i servizi di "
				+ g.getNome() + " ricevono un bonus di " + bonus + "$ e il loro affitto ora vale "
				+ servizio.getPrezzoPagamento() + "$ moltiplicato per il risultato di un lancio di dado");
	}


	/**
	 * Metodo che viene eseguito quando un giocatore passa su un servizio acquistabile 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {
		// SE SI PUò TOGLIERE IL CAST
		Servizi servizi = (Servizi) ti.controllaPosizione(g);
		TastieraSingleton.aggiornaLog("\n"+g.getNome()+" è finito su "+servizi);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Verifica se il servizio è acquistabile
		if (servizi.getAcquistabile()) {
			System.out.println("\nVuoi comprare il servizio? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.prendiInput(0, 1);
			
			if (scelta == 0) {
				// Applica le conseguenze dell'acquisto, inclusa la deduzione del denaro e l'assegnazione del servizio
				gi.conseguenzaAcquistoProprietà(g, servizi, gimpl);
			}
		} else {
			gi.paga(g, servizi.getPrezzoPagamento(), gimpl); // Se il servizio non è acquistabile, il giocatore paga
		}
			

	}

}
