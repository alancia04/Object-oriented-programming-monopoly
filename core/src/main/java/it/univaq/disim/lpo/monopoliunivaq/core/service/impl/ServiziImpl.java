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
	 * @param return
	 */
	@Override
	public boolean controllaGruppo(Giocatore g, TabelloneImpl ti) {
		return false;
	}
	
	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti
	 * Il prezzo base aumenta di 50 per ogni servizio aggiuntiva oltre la prima
	 * @param g
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {
		int numeroServiziPosseduti = g.getMyServizi().size();
		
		// Verifica se il giocatore possiede almeno due stazioni
		if (numeroServiziPosseduti > 1){ 
			int nuovoPrezzo = 15* (numeroServiziPosseduti -1); // Calcola il nuovo incremento del prezzo per ogni servizio aggiuntivo oltre il primo
			
			// Aggiorna il prezzo di pagamento per ogni servizio posseduta
			for (Servizi servizi : g.getMyServizi()) {
				// Aggiunge un incremento al prezzo di base del servizio
				servizi.setPrezzoPagamento( servizi.getPrezzoPagamento() + nuovoPrezzo);
			}
		}
	}

	/**
	 * Metodo che viene eseguito quando un giocatore passa su un servizio acquistabile 
	 * @param g
	 * @param ti
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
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
				gi.conseguenzaAcquistoProprietà(g, servizi, partita);
			}
		} else {
			gi.paga(g, servizi.getPrezzoPagamento(), partita); // Se il servizio non è acquistabile, il giocatore paga
		}
			

	}

}
