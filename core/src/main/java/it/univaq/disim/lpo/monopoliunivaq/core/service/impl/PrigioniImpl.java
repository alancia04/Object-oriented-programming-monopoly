package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Prigioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class PrigioniImpl implements CasellaService<Prigioni>{

	/**
	 * Gestisce le azioni che devono essere eseguite quando un giocatore si trova sulla casella "Prigione"
	 * Verifica se il giocatore è già in prigione e se può uscire
	 * 
	 * @param g Il giocatore che si trova sulla casella "Prigione"
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Prigioni pri, Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		g.setInPrigione(true); 
		
		// Verifica se il giocatore è effettivamente in prigione
	    if (g.getInPrigione()) {
	    	TastieraSingleton.aggiornaLog(String.format("\n%s è finito in prigione!", g.getNome()));
	    	
	        // Controlla se il giocatore può uscire dalla prigione
	        boolean esce = controllaTurno(g, gioco);
	        if (esce) {
	        	TastieraSingleton.aggiornaLog(String.format("\n%s è uscito di prigione!", g.getNome()));
	        	esciPrigione(g); 
	        	gi.spostamento(g, gioco); // Continua con il movimento del giocatore
	        } else {
	        	TastieraSingleton.aggiornaLog(String.format(" Turni in prigione: %d", g.getTurniInPrigione() - 1));	 
	        	GiocatoreServiceFactory.getGiocatoreService(g.getClass()).mosseTurno(g, gioco); // Gestisce le mosse del giocatore
	        }
	    }
	}

	/**
	 * Gestisce l'uscita del giocatore dalla prigione, ripristinando il suo stato
	 * 
	 * @param g
	 */
	public void esciPrigione(Giocatore g) {
		g.setInPrigione(false); 
		g.setTurniInPrigione(0); // Reset dei turni in prigione
	}
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * Il giocatore può uscire pagando una somma o lanciando i dadi
	 * 
	 * @param g Il giocatore che deve uscire dalla prigione
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @return true se il giocatore può uscire dalla prigione, false altrimenti
	 */
	public boolean controllaTurno(Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		TabelloneImpl ti = new TabelloneImpl();
		
		// Se il giocatore ha trascorso 3 turni in prigione, paga per uscire
		if (g.getTurniInPrigione() >= 4) {
			try {
				gi.paga(g, 75, false, gioco);
			} catch (SoldiInsufficientiException e) {}
			return true;
		} else {
			// Turno 0 sicuro non esce
			if (g.getTurniInPrigione() >= 1) {
				
				// Il giocatore tenta di uscire lanciando i dadi
				int primoLancio = ti.lancioDadi();
				int secondoLancio = ti.lancioDadi();
		        TastieraSingleton.aggiornaLog(String.format("\nLancio dei dadi: %d e %d. ", primoLancio, secondoLancio));
		        
				// Verifica se i due lanci dei dadi sono uguali
				if (ti.controllaDadi(primoLancio, secondoLancio)) {
					return true; // Il giocatore esce dalla prigione
				}
			}
			
			// Incrementa i turni in prigione se il giocatore non riesce ad uscire
			g.setTurniInPrigione(g.getTurniInPrigione() + 1);
			return false; // Il giocatore rimane in prigione
		}	
	}
}