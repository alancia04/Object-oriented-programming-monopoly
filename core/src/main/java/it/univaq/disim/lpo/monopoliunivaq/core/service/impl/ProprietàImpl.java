package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ProprietàCompletaException;

public class ProprietàImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Controlla se il giocatore possiede tutte le proprietà di quel colore
	 * 
	 * @param g
	 * @param proprietà
	 * @param return
	 */
	public boolean controllaGruppo(Giocatore g, Proprietà proprietà) {
		// Recupera il colore della proprietà di riferimento
		Color coloreProprietà = proprietà.getColor();
		// Usa uno stream per contare quante proprietà dello stesso colore possiede il
		// giocatore
		long contatore = g.getMyProprietà().stream().filter(p -> p.getColor().equals(coloreProprietà)).count();

		// Verifica se il giocatore possiede tutte le proprietà dello stesso colore
		return contatore == 3;
	}

	/**
	 * Aggiorna il prezzo di pagamento per tutte le proprietà possedute
	 * 
	 * @parag g
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T p) {
		Proprietà proprietà = (Proprietà) p;

		if (controllaGruppo(g, proprietà)) {
			for (Proprietà pr : g.getMyProprietà())
				if (pr.getColor().equals(proprietà.getColor()))
					pr.setPrezzoPagamento(pr.getAffittoBase() + 20);
			TastieraSingleton
					.aggiornaLog(String.format("%s ha completato la terzina di %s!", g.getNome(), proprietà.getNomeColorato()));
			TastieraSingleton.aggiornaLog(String.format(
					"Le proprietà della stessa terzina riceveranno un bonus di 20$ sull'affitto, per un valore totale di %d",
					proprietà.getPrezzoPagamento()));
		} else { // Se non ho la terzina non ho neanche le case, quindi ogni prezzo torna a
					// quello originale
			for (Proprietà pr : g.getMyProprietà())
				if (pr.getColor().equals(proprietà.getColor())) {
					pr.setNumCase(0);
					pr.setPrezzoPagamento(pr.getAffittoBase());
				}
		}
	}

	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti =new TabelloneImpl();
		// Recupera la proprietà sulla casella basata sulla posizione
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g, gimpl);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), proprietà));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (proprietà.getAcquistabile()) {
			// Giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println("\nVuoi comprare la proprietà? \n1: Sì, 2: No");
				int scelta = TastieraSingleton.prendiInput(1, 2);
				if (scelta == 1) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gimpl);
				}
			} else {
				// Giocatore virtuale
				List<Proprietà> proprietàStessoColore = g.getMyProprietà().stream()
						.filter(p -> p.getColor().equals(proprietà.getColor())).collect(Collectors.toList());

				// Se il giocatore virtuale ha quasi tutte le proprietà dello stesso colore o ha
				// abbastanza soldi, acquista
				if (g.getPortafoglio() >= 300
						|| (proprietàStessoColore.size() == 2 && g.getPortafoglio() >= proprietà.getPrezzoAcquisto())) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gimpl);
				}
			}
		} else {
			// Pagamento dell'affitto
			if (!g.getMyProprietà().contains(proprietà)) {
				Giocatore proprietario = gimpl.trovaProprietario(proprietà);
				gi.paga(g, proprietà.getPrezzoPagamento(), gimpl);
				// Controlla che sia il proprietario che l'ospite non stiano in bancarotta
                if (gimpl.getGioco().getGiocatori().contains(proprietario) && gimpl.getGioco().getGiocatori().contains(g)) {
                	gi.incassa(proprietario, proprietà.getPrezzoPagamento());
                }
			}
		}
	}

	/**
	 * Questo metodo gestisce l'aggiunta di una casa su una proprietà e
	 * l'aggiornamento del prezzo di pagamento basato sul numero di case costruite.
	 * Viene chiamato solo quando si costruiscono case.
	 * 
	 * @param g Il giocatore che possiede la casa
	 * @param p La proprietà su cui viene costruita la casa.
	 */
	public void casaAggiunta(Giocatore g, Proprietà p) {
		// Controlla se il giocatore è virtuale e che la proprietà abbia un massimo di 4 case
		if (g.getIsVirtuale()) {
			// Incrementa il numero di case della proprietà di 1
			p.setNumCase(p.getNumCase() + 1);
		}
		// Incrementa il numero di case prima di calcolare il bonus
		int bonus = p.getNumCase() * 50;
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + bonus); // p.getAffittoBase() + 20 è il prezzo della proprietà
																// con terzina, che devi implicitamente avere per
																// costruire una casa
		TastieraSingleton.aggiornaLog(String.format(
				"\nGrazie alla costruzione di case, la proprietà %s riceve un bonus sull'affitto di %d, per un affitto totale di %d",
				p.getNomeColorato(), bonus, p.getPrezzoPagamento()));
	}

	/**
	 * 
	 * 
	 * @param g
	 * @param p
	 */
	public void casaRimossa(Giocatore g, Proprietà p) {
		
		// Decrementa il numero di case prima di calcolare il malus
		int malus = p.getNumCase() * 50;
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + malus); 
		
		TastieraSingleton.aggiornaLog(String.format(
				"\nA causa della rimozione di case, la proprietà %s riceve un malus sull'affitto di %d, per un affitto totale di %d",
				p.getNomeColorato(), malus, p.getPrezzoPagamento()));
	}
			
	/**
	 * Metodo per costruire una casa sulla proprietà
	 * 
	 * @param g
	 * @param ti
	 * @param proprietà
	 */
	public void costruisciCasa(Giocatore g, GiocoImpl gimpl) throws NoProprietàException, ProprietàCompletaException {
		if (g.getMyProprietà().isEmpty())
			throw new NoProprietàException("Non hai proprietà su cui costruire case!");
		
	    List<Proprietà> proprietàOrdinata = g.getMyProprietà().stream()
	            .sorted(Comparator.comparingInt(Proprietà::getNumero)) // Ordina in base alla posizione della proprietà
	            .collect(Collectors.toList());
		// Usa uno stream per ottenere i nomi delle proprietà
		List<String> list = proprietàOrdinata.stream().map(Proprietà::getNomeColorato) // Ottieni solo i nomi delle proprietà
				.collect(Collectors.toList());
		
		// Scegli la proprietà su cui costruire casa
		System.out.println("Su quale proprietà vuoi costruire una casa?");
		int n = TastieraSingleton.inputMultiplo(list);
		Proprietà proprietà = proprietàOrdinata.get(n);

		// Chiama controlla gruppo per verificare che il giocatore possegga tutte le
		// proprietà del gruppo
		boolean possiedeTutteLeProprietà = controllaGruppo(g, proprietà);
		try {
			// Veriica se il giocatore posside tutte le proprietà del gruppo
			if (!possiedeTutteLeProprietà)
				throw new NoTerzinaException("Non hai la terzina di questa proprietà!");
			// Controlla il numero di case sulla proprietà
			if (proprietà.getNumCase() >= 4) {
				throw new ProprietàCompletaException(
						String.format("Hai già costruito il numero massimo di case su %s", proprietà.getNomeColorato()));
			} else {
				// Incrementa il numero di case sulla proprietà
				GiocatoreImpl gi = new GiocatoreImpl();
				gi.paga(g, proprietà.getPrezzoCase(), gimpl);
				proprietà.setNumCase(proprietà.getNumCase() + 1);
				TastieraSingleton.aggiornaLog(String.format("%s ha costruito una casa su %s. Numero di case: %d",
						g.getNome(), proprietà.getNomeColorato(), proprietà.getNumCase()));
				casaAggiunta(g, proprietà);
			}

		} catch (NoTerzinaException | ProprietàCompletaException e) {
			System.out.println(e.getMessage());
		}
	}
}
