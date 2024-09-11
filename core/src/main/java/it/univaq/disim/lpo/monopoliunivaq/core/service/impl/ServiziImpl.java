package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ServiziImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti Il prezzo base
	 * aumenta di 50 per ogni servizio aggiuntiva oltre la prima
	 * 
	 * @param g
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T servizio) {
		int numeroServiziPosseduti = g.getMyServizi().size();
		// 1 servizio: +0
		int bonus = 10 * (numeroServiziPosseduti - 1); // 2 servizii: +10
														// 3 servizi: +20
														// ...
		for (Servizi s : g.getMyServizi())
			s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST + bonus);
		TastieraSingleton.aggiornaLog(String.format(
				"Con una combo di %d servizi, ora i servizi di %s ricevono un bonus di %d$ e il loro affitto ora vale %d$ moltiplicato per il risultato di un lancio di dado",
				g.getMyServizi().size(), g.getNome(), bonus, servizio.getPrezzoPagamento()));
	}
	
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti =new TabelloneImpl();
		// Recupera la stazione sulla casella basata sulla posizione
	    Servizi servizio = (Servizi) ti.controllaPosizione(g, gimpl);
	    TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), servizio));
	    GiocatoreImpl gi = new GiocatoreImpl();
	    
	    if (servizio.getAcquistabile()) {  
	        // Giocatore umano
	        if (!g.getIsVirtuale()) {
	            System.out.println("\nVuoi comprare il servizio? (1 = Sì, 2 = No)");
	            int scelta = TastieraSingleton.prendiInput(1, 2);

	            if (scelta == 1) {
	                gi.conseguenzaAcquistoProprietà(g, servizio, gimpl);  
	            }
	        } else {
	        	// Giocatore virtuale
	        	// Se il giocatore virtuale ha almeno 2 servizi o ha
				// abbastanza soldi, acquista
	            if (g.getPortafoglio() >= 200 || (g.getMyServizi().size() >= 2 && g.getPortafoglio() >= servizio.getPrezzoAcquisto())) {
	                gi.conseguenzaAcquistoProprietà(g, servizio, gimpl);  
	            }
	        }
	    } else {
	    	// Pagamento dell'affitto
            if (!g.getMyServizi().contains(servizio)) {  
                Giocatore proprietario = gimpl.trovaProprietario(servizio);  
                gi.paga(g, servizio.getPrezzoPagamento(), gimpl);  
                // Controlla che sia il proprietario che l'ospite non stiano in bancarotta
                if (gimpl.getGioco().getGiocatori().contains(proprietario) && gimpl.getGioco().getGiocatori().contains(g)) {
                	gi.incassa(proprietario, servizio.getPrezzoPagamento());  
                }
            }
	    }
	}
}
