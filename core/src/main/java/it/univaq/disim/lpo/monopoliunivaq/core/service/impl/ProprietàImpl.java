package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ProprietàImpl implements CasellaService, CaselleProprietàService{
	
	/**
	 * Controlla se il giocatore possiede tutte le proprietà di quel colore
	 * @param g
	 * @param proprietà
	 * @param return
	 */
	@Override
	public boolean controllaGruppo (Giocatore g, Proprietà proprietà) {
		// Recupera il colore della proprietà di riferimento
		Color coloreProprietà = proprietà.getColor();
		int contatore = 0;
		
		// Conta quante proprietà dello stesso colore possiede il giocatore
		for (Proprietà p : g.getMyProprietà()) {
			if (p.getColor().equals(coloreProprietà)) {
				contatore++;
			}
		}
		// Verifica se il giocatore possiede tutte le proprietà dello stesso colore
		return contatore == 3; // >= 3
	}
	
	/**
	 * Aggiorna il prezzo di pagamento per tutte le proprietà possedute
	 * @parag g
	 */
	@Override
	public void aggiornaPrezzo(Giocatore g) {
		GiocatoreImpl gi = new GiocatoreImpl();
	  //int numeroCase = gi.aggiungiCase(0); // Il metodo aggiungiCase deve possedere il numero di case della proprietà
	  //int p                                // Prezzo iniziale della proprietà (TabelloneSingleton)
		// Se diamo a GiocatoreImpl un metodo che legga "controllaGruppo" possiamo richiamarlo
		// Altrimneti sono costretto ad aggiungere il parametro 'TabelloneImpl' ad aggiornaPrezzo
		// E quindi anche alla classe [CaselleProprietàService]
	}

	/**
	 * Metodo che viene eseguito quando un giocatore passa su una proprietà acquistabile 
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
		//SE SI PUò TOGLIERE IL CAST
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g); 
		TastieraSingleton.aggiornaLog("\n"+g.getNome()+" è finito su "+proprietà);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Verifica se la proprietà è acquistabile
		if (proprietà.getAcquistabile()) {
			System.out.println("\nVuoi comprare la proprietà? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.prendiInput(0, 1);
			
			if (scelta == 0) {
				// Applica le conseguenze dell'acquisto, inclusa la deduzione del denaro e l'assegnazione della proprietà
				gi.conseguenzaAcquistoProprietà(g, proprietà, partita);
			}
		} else {
			gi.paga(g, proprietà.getPrezzoPagamento(), partita); // Se la proprietà non è acquistabile, il giocatore paga l'affitto
		}
	}
	
	/**
	 * Metodo per costruire una casa sulla proprietà
	 * @param g
	 * @param ti
	 * @param proprietà
	 */
	public void aggiornaNumCase(Giocatore g, Proprietà proprietà) {
		// Chiama controlla gruppo per verificare che il giocatore possegga tutte le proprietà del gruppo
		boolean possiedeTutteLeProprietà = controllaGruppo(g, proprietà);
		
		// Veriica se il giocatore posside tutte le proprietà del gruppo
		if (possiedeTutteLeProprietà) {
			// Veifica che la proprietà sia effetivamente acquistata dal giocatore
			if (g.getMyProprietà().contains(proprietà)) {
				// Controlla il numero di case sulla proprietà
				if (proprietà.getNumCase() >= 4) {
					System.out.println("Hai già costruito il numero massimo di case su " + proprietà.getNome() + ".");
				} else {
					// Incrementa il numero di case sulla proprietà
					proprietà.setNumCase(proprietà.getNumCase() + 1);
					TastieraSingleton.aggiornaLog(g.getNome()+" ha costruito una su "+ proprietà.getNome() + ". Numero di case: " + proprietà.getNumCase());
				}
			}
		}
	}
	
}
