package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class TasseImpl implements CasellaService{

	/**
	 * 
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
        int importoTassa = 100; // Importo della tassa 
        
        // Verifica il saldo e gestire la bancarotta
        GiocatoreImpl gi = new GiocatoreImpl();
        
        // Verifica se il giocatore ha abbastanza soldi per pagare la tassa
        if (gi.controlloSoldi(g, importoTassa)) {
        	
            // Detrarre l'importo della tassa dal denaro del giocatore
        	gi.paga(g, importoTassa, partita);
        	
            // Aggiorna il log per informare l'utente
            TastieraSingleton.aggiornaLog(g.getNome() + " ha pagato una tassa di " + importoTassa + " Euro.");
            
        } else {
        	// Se il giocatore non ha abbastanza soldi, gestisce la situazione di bancarotta
        	gi.bancarotta(partita, g);
        }
    }
}
