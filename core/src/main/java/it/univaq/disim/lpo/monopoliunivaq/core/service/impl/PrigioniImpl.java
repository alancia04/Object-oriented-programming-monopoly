package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;

public class PrigioniImpl implements CasellaService{

	/**
	 * Gestisce le azioni che devono essere eseguite quando un giocatore si trova sulla casella "Prigione"
	 * Verifica se il giocatore è già in prigione e se può uscire
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		GiocatoreImpl gi = new GiocatoreImpl();
		g.setInPrigione(true);
		// Verifica se il giocatore è attualmente in prigione
	    if (g.getInPrigione()) {
	    	TastieraSingleton.aggiornaLog(String.format("\n%s è in prigione!", g.getNome()));
	        
	        // Controlla se il giocatore può uscire dalla prigione
	        boolean esce = controllaTurno(g, gimpl);
	        if (esce) {
	        	TastieraSingleton.aggiornaLog(String.format("%s è uscito di prigione!", g.getNome()));
	        	esciPrigione(g);
	        	gi.spostamento(g, gimpl);
	        } else {
	        	TastieraSingleton.aggiornaLog(String.format("Turni in prigione: %d", g.getTurniInPrigione() - 1));
	        }
	    }
	}

	/**
	 * Gestisce l'uscita del giocatore dalla prigione, resettando il suo stato di prigione
	 * @param g
	 */
	public void esciPrigione(Giocatore g) {
		g.setInPrigione(false); 
		g.setTurniInPrigione(0); // Reset dei turni in prigione
	}
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * Il giocatore può uscire pagando una somma o lanciando i dadi
	 * @param g
	 * @param partita
	 * @return
	 */
	public boolean controllaTurno(Giocatore g, GiocoImpl gimpl) {
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Se il giocatore ha trascorso 3 turni in prigione, paga per uscire
		if (g.getTurniInPrigione() >= 4) {
			gi.paga(g, 125, gimpl);
			return true; // Il giocatore esce dalla prigione
		} else {
			if (g.getTurniInPrigione() == 1) {
				return false;
			} else {
				// Il giocatore tenta di uscire lanciando i dadi
				int primoLancio = gi.lancioDadi();
				int secondoLancio = gi.lancioDadi();
				// Mostra il risultato del lancio dei dadi
		        TastieraSingleton.aggiornaLog(String.format("Lancio dei dadi: %d e %d", primoLancio, secondoLancio));
				// Verifica se i due lanci dei dadi sono uguali
				if (gi.controllaDadi(primoLancio, secondoLancio)) {
					esciPrigione(g); // Il giocatore esce dalla prigione
					return true; 
				}
			}
			// Incrementa i turni in prigione se il giocatore non riesce ad uscire
			g.setTurniInPrigione(g.getTurniInPrigione() + 1);
			return false; // Il giocatore rimane in prigione
		}	
	}
			}