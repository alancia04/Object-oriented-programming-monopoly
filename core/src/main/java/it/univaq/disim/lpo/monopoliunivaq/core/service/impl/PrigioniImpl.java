package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class PrigioniImpl implements CasellaService{

	/**
	 * Metodo che viene eseguito quando un giocatore si trova nella casella prigone
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
		// Controlla se il giocatore è già in prigione
	    if (g.getInPrigione()) {
	        System.out.println(g.getNome() + " è in prigione.");
	        
	        // Controlla se il giocatore può uscire
	        boolean esce = controllaTurno(g, partita);
	        if (esce) {
	            System.out.println(g.getNome() + " è uscito di prigione!");
	            esciPrigione(g);
	        } else {
	            System.out.println(g.getNome() + " rimane in prigione. Turni in prigione: " + g.getTurniInPrigione());
	        }
	    }
	}

	/**
	 * Metodo per far uscire un giocatore dalla prigione
	 * @param g
	 */
	public void esciPrigione(Giocatore g) {
		g.setInPrigione(false); 
		g.setTurniInPrigione(0); // Reset dei turni in prigione
	}
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * @param g
	 * @return
	 */
	public boolean controllaTurno(Giocatore g, Gioco partita) {
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Se il giocatore ha trascorso 3 turni in prigione, paga per uscire
		if (g.getTurniInPrigione() >= 3) {
			gi.paga(g, 125, partita); 
			return true;
		} else {
			int primoLancio = gi.lancioDadi();
			int secondoLancio = gi.lancioDadi();
			
			// Il giocatore lancia due volte i dadi. Se escono lo stesso numero, esce dalla prigione
			if (gi.controllaDadi(primoLancio, secondoLancio)) {
				esciPrigione(g);
				return true; // Esce dalla prigione
			}
		}
		g.setTurniInPrigione(g.getTurniInPrigione() + 1); // Incrementa i turni in prigione di 1
		return false; 
	}
	
}