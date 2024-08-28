package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;

public class ProprietàImpl implements CasellaService, CaselleProprietàService{

	@Override
	public void controllaGruppo() {
		// Metodo per controllare il possesso del gruppo

	}

	@Override
	public void aggiornaPrezzo(Giocatore g) {
		// Metodo per aggiornare il prezzo della proprietà in base al giocatore

	}

	@Override
	public void azioni(Giocatore g, TabelloneImpl ti) {
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g);
		GiocatoreImpl gi = new GiocatoreImpl();
		
		// Logica per acquistare la proprietà
		if (proprietà.getAcquistabile()) {
			System.out.println("Vuoi comprare la proprietà? (0 = Sì, 1 0 No)");
			int scelta = TastieraSingleton.getIstanza().leggiInteger();
			
			
			if (scelta == 0) {
				if (gi.controllaSoldi(g, proprietà.getPrezzoPagamento())) { 
					gi.acquistaProprietà(g, proprietà); // Controllare che siano presenti nella classe GiocatoreImpl (Per Andrea)
				} else {
					System.out.println(g.getNome() + " non ha abbastanza soldi per acquistare " + proprietà.getNome());
				}
			}
		} else {
			// Se la proprietà non è acquistabile, il giocatore deve pagare
			gi.paga(g, proprietà.getPrezzoPagamento());
		}
			

	}
	
	// Metodo per costruire una casa sulla proprietà
	public void aggiornaNumCase(Giocatore g, Proprietà proprietà) {
		if (!g.getMyProprietà().contains(proprietà)) {
			return; // Esce dal metodo se la proprietà non appartiene al giocatore
		}
		if (proprietà.getNumCase() >= 4) {
			System.out.println("hai già costruito il numero massimo di case su " + proprietà.getNome() + ".");
		} else {
			// Incrementa il numero di case sulla proprietà
			proprietà.setNumCase(proprietà.getNumCase() + 1);
			System.out.println("Casa costruita su "+ proprietà.getNome() + ". Numero di case: " + proprietà.getNumCase());
		}
	}
}
