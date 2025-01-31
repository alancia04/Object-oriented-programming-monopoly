package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Prigione;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

/**
 * Implementazione del servizio per la casella "Prigione" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe gestisce le azioni che devono essere eseguite quando un giocatore si trova sulla casella 
 * "Prigione".
 * </p>
 * 
 */
public class PrigioneImpl implements CasellaService<Prigione>{

	/**
	 * Gestisce le azioni che devono essere eseguite quando un giocatore si trova sulla casella "Prigione".
	 * Verifica se il giocatore è già in prigione e se può uscire; il giocatore rimane fermo
	 * in prigione per 3 turni, al termine dei quali deve pagare una somma per poter uscire;
	 * quando arriva il suo turno, può comunque lanciare i dadi, e se risulta in un
	 * lancio doppio, può uscire immediatamente di prigione senza pagare nulla. 
	 * 
	 * @param pri	L'istanza della classe.
	 * @param g 	Il giocatore che si trova sulla casella "Prigione".
	 * @param gioco L'istanza del gioco corrente.
	 */
	@Override
	public void azioni(Prigione pri, Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		g.setInPrigione(true); 
		
		// Verifica se il giocatore è effettivamente in prigione
	    if (g.getInPrigione()) {
	    	TerminaleSingleton.aggiornaLog(String.format("\n%s è finito in prigione! ", g.getNome()));
	    	TerminaleSingleton.longSleep();
	        // Controlla se il giocatore può uscire dalla prigione
	        boolean esce = gi.controllaTurno(g, gioco);
	        if (esce && gioco.getGiocatori().contains(g)) {
	        	TerminaleSingleton.aggiornaLog(String.format("\n%s è uscito di prigione!", g.getNome()));
	        	TerminaleSingleton.longSleep();
	        		gi.esciPrigione(g);
	        		gi.spostamento(g, gioco); // Continua con il movimento del giocatore
	        } else if (gioco.getGiocatori().contains(g)) {
	        	TerminaleSingleton.aggiornaLog(String.format("Turni in prigione: %d", g.getTurniInPrigione() - 1));
	        	TerminaleSingleton.shortSleep();
	        	GiocatoreServiceFactory.getGiocatoreService(g.getClass()).mosseTurno(g, gioco); // Gestisce le mosse del giocatore
	        }
	    }
	}
}