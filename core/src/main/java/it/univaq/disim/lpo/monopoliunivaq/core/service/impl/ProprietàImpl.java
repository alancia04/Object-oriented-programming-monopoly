package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

public class ProprietàImpl implements CasellaService, CaselleProprietàService{
	
	// Variabile di istanza per memorizzare il risultato di controllaGruppo
	private int risultatoGruppo = 1; // 0 se il giocatore possiede tutte le proprietà di un colore

	/**
	 * Controlla se il giocatore possiede tutte le proprietà di quel colore
	 */
	@Override
	public void controllaGruppo(Giocatore g, TabelloneImpl ti) {
		Proprietà controlloProprietà = (Proprietà) ti.controllaPosizione(g);
		
		//Recupera il colore della proprietà
		Color coloreProprietà = null;
		for (ListaProprietà listaProprietà : ListaProprietà.values()) {
			if (listaProprietà.name().equals(controlloProprietà.getNome())) {
				coloreProprietà = listaProprietà.getColor();
				break;
			}
		}
		
		risultatoGruppo = 0; // Supponiamo inizialmente che il giocatore possegga tutte le proprietà di quel colore
		
		// Controllo 
		for (ListaProprietà listaProprietà : ListaProprietà.values()) {
			if (listaProprietà.getColor().equals(coloreProprietà)) {
				boolean controlloColore = false;
				for (Proprietà proprietà : g.getMyProprietà()) {
					if (proprietà.getNome().equals(listaProprietà.name())) {
						controlloColore =true;
						break;
					}
				}
				if (!controlloColore) {
					risultatoGruppo = 1; // Il giocatore non possiede tutte le proprietà di quel colore
				}
			}
		}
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
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare la proprietà
		if (proprietà.getAcquistabile()) {
			System.out.println("Vuoi comprare la proprietà? (0 = Sì, 1 = No)");
			int scelta = TastieraSingleton.prendiInput(0,1);
			
			
			if (scelta == 0) {
				// Controlla se il giocatore ha abbastanza soldi per acquistare la proprietà
				if (gi.controllaSoldi(g, proprietà.getPrezzoPagamento())) { 
					gi.acquistaProprietà(g, proprietà); // Controllare che siano presenti nella classe GiocatoreImpl (Per Andrea)
				} else {
					System.out.println(g.getNome() + " non ha abbastanza soldi per acquistare " + proprietà.getNome());
				}
			}
		} else {
			gi.paga(g, proprietà.getPrezzoPagamento(), partita); // Se la proprietà non è acquistabile, il giocatore paga l'affitto
			System.out.println(g.getNome() + " ha pagato " + proprietà.getPrezzoPagamento() + " di affitto per " + proprietà.getNome());
		}
	}
	
	/**
	 * Metodo per costruire una casa sulla proprietà
	 * @param g
	 * @param ti
	 * @param proprietà
	 */
	public void aggiornaNumCase(Giocatore g, TabelloneImpl ti, Proprietà proprietà) {
		
		// Chiama controllaGruppo per aggiornare risultatoGruppo
		controllaGruppo(g, ti);

		// Verifica se il giocatore possiede tutte le proprietà del gruppo
		if (risultatoGruppo == 0) {
			// Veifica che la proprietà sia effetivamente acquistata dal giocatore
			if (g.getMyProprietà().contains(proprietà)) {
				// Controlla il numero di case sulla proprietà
				if (proprietà.getNumCase() >= 4) {
					System.out.println("hai già costruito il numero massimo di case su " + proprietà.getNome() + ".");
				} else {
					// Incrementa il numero di case sulla proprietà
					proprietà.setNumCase(proprietà.getNumCase() + 1);
					System.out.println("Casa costruita su "+ proprietà.getNome() + ". Numero di case: " + proprietà.getNumCase());
				}
			}
		}
	}
}
