package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class StazioniImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutte le stazioni possedute Il prezzo
	 * base aumenta di 50 per ogni stazione aggiuntiva oltre la prima
	 * 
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
		TastieraSingleton.aggiornaLog(String.format(
				"Con una combo di %d stazioni, ora le stazioni di %s ricevono un bonus di %d$ e il loro affitto ora vale %d$",
				g.getMyStazioni().size(), g.getNome(), bonus, stazione.getPrezzoPagamento()));
	}
	
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti =new TabelloneImpl();
	    // Recupera la stazione sulla casella basata sulla posizione
	    Stazioni stazioni = (Stazioni) ti.controllaPosizione(g, gimpl);
        TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), stazioni));
        GiocatoreImpl gi = new GiocatoreImpl();
	    // Verifica se la stazione è stata trovata e gestisce il caso in cui non lo sia
	    if (stazioni.getAcquistabile()) {
	    	// Giocatore umano
	    	if (!g.getIsVirtuale()) {
	            System.out.println("\nVuoi comprare la stazione? \n1: Sì, 2: No");
	            int scelta = TastieraSingleton.prendiInput(1, 2);

	            if (scelta == 1) {
	                gi.conseguenzaAcquistoProprietà(g, stazioni, gimpl);
	            }
	        } else {
	        	// Giocatore virtuale
	        	// Se il giocatore virtuale ha almeno 2 stazioni o ha
				// abbastanza soldi, acquista
	        	if (g.getPortafoglio() >= 300 || (g.getMyStazioni().size() >= 2 && g.getPortafoglio() >= stazioni.getPrezzoAcquisto())) {
	        		gi.conseguenzaAcquistoProprietà(g, stazioni, gimpl);
	        	}
	        }
	    } else {
	    	// Pagamento dell'affitto
	    	if (!g.getMyStazioni().contains(stazioni)) {
	            Giocatore proprietario = gimpl.trovaProprietario(stazioni);  // Trova il proprietario della stazione
	            gi.paga(g, stazioni.getPrezzoPagamento(), gimpl);  // Il giocatore paga
	            // Controlla che sia il proprietario che l'ospite non stiano in bancarotta
	            if (gimpl.getGioco().getGiocatori().contains(proprietario) && gimpl.getGioco().getGiocatori().contains(g)) {
	            	gi.incassa(proprietario, stazioni.getPrezzoPagamento()); // Il proprietario incassa
	            }
	    	}
	    }
	}
}
