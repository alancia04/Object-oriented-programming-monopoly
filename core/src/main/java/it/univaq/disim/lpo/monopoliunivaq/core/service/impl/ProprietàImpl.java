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
import it.univaq.disim.lpo.monopoliunivaq.core.service.ProprietàCompletaException;

public class ProprietàImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Verifica se un giocatore possiede tutte le proprietà dello stesso colore (terzina).
	 * 
	 * @param g Il giocatore da verificare
	 * @param proprietà La proprietà di riferimento per il colore
	 * @return true se il giocatore ha la terzina, false altrimenti
	 */
	public boolean controllaGruppo(Giocatore g, Proprietà proprietà) {
		
		// Recupera il colore della proprietà di riferimento
		Color coloreProprietà = proprietà.getColor();
		
		// Conta quante proprietà dello stesso colore possiede il Giocatore
		long contatore = g.getMyProprietà().stream().filter(p -> p.getColor().equals(coloreProprietà)).count();

		// Verifica se il giocatore possiede tutte le proprietà dello stesso colore
		return contatore == 3;
	}

	/**
	 * Aggiorna il prezzo di pagamento per tutte le proprietà possedute.
	 * 
	 * @param <T> Il tipo di proprietà, estende CaselleProprietà.
	 * @parag g Il gioctore che possiede la proprietà
	 * @param p La proprietà di riferimento per il colore
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T p) {
		Proprietà proprietà = (Proprietà) p;

		if (controllaGruppo(g, proprietà)) {		
			// Se il giocatore possiede la terzina aggiorna il prezzo di pagamento
			for (Proprietà pr : g.getMyProprietà())
				if (pr.getColor().equals(proprietà.getColor()))
					pr.setPrezzoPagamento(pr.getAffittoBase() + 20);
			TastieraSingleton
					.aggiornaLog(String.format("%s ha completato la terzina di %s!", g.getNome(), proprietà.getNome()));
			TastieraSingleton.aggiornaLog(String.format(
					"Le proprietà della stessa terzina riceveranno un bonus di 20$ sull'affitto, per un valore totale di %d",
					proprietà.getPrezzoPagamento()));
		} else {			
			// Se non possiede la terzina, resetta il numero di case ed il prezzo di pagamento
			for (Proprietà pr : g.getMyProprietà())
				if (pr.getColor().equals(proprietà.getColor())) {
					pr.setNumCase(0);
					pr.setPrezzoPagamento(pr.getAffittoBase());
				}
		}
	}

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Proprietà".
	 * 
	 * @parag g Il gioctore che si trova sulla proprietà
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti =new TabelloneImpl();
		// Recupera la proprietà sulla casella in cui si trova il giocatore
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g, gimpl);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), proprietà));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (proprietà.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println("\nVuoi comprare la proprietà? \n1: Sì, 2: No");
				int scelta = TastieraSingleton.prendiInput(1, 2);
				if (scelta == 1) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gimpl);
				}else { // if(scelta == 2)
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			} else {
				// Gestione per giocatore virtuale
				List<Proprietà> proprietàStessoColore = g.getMyProprietà().stream()
						.filter(p -> p.getColor().equals(proprietà.getColor())).collect(Collectors.toList());
				// Se il giocatore virtuale ha quasi tutta la terzina o abbastanza soldi, acquista la proprietà
				if (g.getPortafoglio() >= 300
						|| (proprietàStessoColore.size() == 2 && g.getPortafoglio() >= proprietà.getPrezzoAcquisto())) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gimpl);
				}else {
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la proprietà
			if (!g.getMyProprietà().contains(proprietà)) {
				Giocatore proprietario = gimpl.trovaProprietario(proprietà);
				TastieraSingleton.aggiornaLog(String.format("\nLa proprietà è posseduta da %s: %s deve pagare un affitto di %d", proprietario.getNome(), g.getNome(), proprietà.getPrezzoPagamento()));
				gi.paga(g, proprietà.getPrezzoPagamento(), gimpl);
				// Verifica che nè il giocatore nè il proprietario siano in bancarotta
                if (gimpl.getGioco().getGiocatori().contains(proprietario) && gimpl.getGioco().getGiocatori().contains(g)) {
                	gi.incassa(proprietario, proprietà.getPrezzoPagamento());
                }
			}
		}
	}

	/**
	 * Aggiunge una casa alla proprietà e aggiorna il prezzo di pagamento.
	 * 
	 * @param g Il giocatore che possiede la casa
	 * @param p La proprietà su cui viene costruita la casa.
	 */
	public void casaAggiunta(Giocatore g, Proprietà p) {
		// Gestione per giocatore virtuale
		if (g.getIsVirtuale()) {
			// Incrementa il numero di case della proprietà di 1
			p.setNumCase(p.getNumCase() + 1);
		}
		// Calcola il bonus in base al numero di case
		int bonus = p.getNumCase() * 50;
		// Aggiorna il prezzo di pagamento della proprietà con il bonus
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + bonus); // p.getAffittoBase() + 20 è il prezzo della proprietà
																// con terzina, che devi implicitamente avere per
																// costruire una casa
		// Aggiorna il log
		TastieraSingleton.aggiornaLog(String.format(
				"\nGrazie alla costruzione di case, la proprietà %s riceve un bonus sull'affitto di %d, per un affitto totale di %d",
				p.getNome(), bonus, p.getPrezzoPagamento()));
	}

	/**
	 * Aggiorna il prezzo di pagamento in base al numero di case rimosse.
	 * 
	 * @param g Il giocatore che possiede la proprietà
	 * @param p La proprietà alla quale viene modificato il prezzo
	 */
	public void casaRimossa(Giocatore g, Proprietà p) {
		// Calcola il malus in base al numero di case
		int malus = p.getNumCase() * 50;
		// Aggiorna il prezzo di pagamento della proprietà con il malus
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + malus); 
		
		// Aggiorna il log
		TastieraSingleton.aggiornaLog(String.format(
				"\nA causa della rimozione di case, la proprietà %s riceve un malus sull'affitto di %d, per un affitto totale di %d",
				p.getNome(), malus, p.getPrezzoPagamento()));
	}
			
	/**
	 * Costruisce una casa su una delle proprietà del giocatore.
	 * <p>
	 * Il metodo consente al giocatore di costruire una casa su una delle sue proprietà
	 * che fa parte di un gruppo di proprietà (terzina) su cui ha già costruito case. 
	 * Il giocatore deve possedere la proprietà e avere il numero sufficiente di fondi 
	 * per effettuare l'acquisto. Se la proprietà ha già il numero massimo di case (4),
	 * viene sollevata un'eccezione {@link ProprietàCompletaException}. Se il giocatore non
	 * possiede alcuna proprietà su cui costruire, viene sollevata un'eccezione
	 * {@link NoProprietàException}.
	 * </p>
	 *
	 * @param g Il giocatore su cui costruire la casa
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @throws NoProprietàException Se il giocatore non possiede proprietà su cui costruire
	 * @throws ProprietàCompletaException Se la proprietà selezionata ha già il numero massimo di case
	 */
	public void costruisciCasa(Giocatore g, GiocoImpl gimpl) throws NoProprietàException, ProprietàCompletaException {
		if (g.getMyProprietà().isEmpty())
			throw new NoProprietàException("Non hai proprietà su cui costruire case!");
		ProprietàImpl pI = new ProprietàImpl(); 
		// Crea la lista di terzine
		List<Proprietà> terzine = g.getMyProprietà().stream()
				.filter(p -> pI.controllaGruppo(g, p)).collect(Collectors.toList());
		// Rimuove quelle che hanno 4 case
		List<Proprietà> terzineOrd = terzine.stream()
			            .sorted(Comparator.comparingInt(Proprietà::getNumero))
			            .collect(Collectors.toList());

		
		Proprietà proprietà = null;
		
		// Viene scelta la proprietà su cui costruire casa
		if (terzineOrd.isEmpty()) {
			System.out.println("Non hai alcuna terina su cui costruire una casa");
			return;
		} else {
			System.out.println("Su quale proprietà vuoi costruire una casa?");
			int n = TastieraSingleton.inputMultiplo(terzineOrd);
			proprietà = terzineOrd.get(n);
		}

		try {
			if (proprietà.getNumCase() >= 4) {
				throw new ProprietàCompletaException(
						String.format("Hai già costruito il numero massimo di case su %s", proprietà.getNome()));
			} else {
				// Incrementa il numero di case sulla proprietà
				GiocatoreImpl gi = new GiocatoreImpl();
				gi.paga(g, proprietà.getPrezzoCase(), gimpl);
				proprietà.setNumCase(proprietà.getNumCase() + 1);
				TastieraSingleton.aggiornaLog(String.format("%s ha costruito una casa su %s. Numero di case: %d",
						g.getNome(), proprietà.getNome(), proprietà.getNumCase()));
				casaAggiunta(g, proprietà);
			}

		} catch ( ProprietàCompletaException e) {
		}
	}
}