package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaricatoreLista;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class ProprietaImpl extends CasellaProprietaAbstractImpl<Proprieta> implements CasellaProprietaService {

	/**
	 * Verifica se un giocatore possiede tutte le proprietà dello stesso colore
	 * (terzina).
	 * 
	 * @param g         Il giocatore da verificare
	 * @param proprietà La proprietà di riferimento per il colore
	 * @return true se il giocatore ha la terzina, false altrimenti
	 */
	public boolean controllaGruppo(Giocatore g, Proprieta proprietà) {

		// Recupera il colore della proprietà di riferimento
	    String coloreProprietà = proprietà.getColore();
	    GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
	    
	    // Conta quante proprietà dello stesso colore possiede il Giocatore
	    long contatore = gi.getMyProprieta(g).stream().filter(p -> p.getColore().equals(coloreProprietà)).count();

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
	public <T extends CasellaProprieta> void aggiornaPrezzo(Giocatore g, T p) {
		Proprieta proprieta = (Proprieta) p;
		GiocatoreService gI = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		
		if (controllaGruppo(g, proprieta)) {
			// Se il giocatore possiede la terzina aggiorna il prezzo di pagamento
			for (Proprieta pr : gI.getMyProprieta(g))
				if (pr.getColore().equals(proprieta.getColore()))
					pr.setPrezzoPagamento(pr.getAffittoBase() + 20);
			
			// Carica la mappa delle terzine
	        Map<String, List<String>> mappaTerzine = CaricatoreLista.caricaTerzine();
	        // Ottieni la lista delle righe per il colore specificato
	        List<String> righeColore = mappaTerzine.get(proprieta.getColore());
	        
	        // Prendi la prima riga come nome della terzina
            String terzina = righeColore.get(0);
            TerminaleSingleton.aggiornaLog(
                String.format("\n%s ha completato la terzina di %s!", g.getNome(), terzina));
            TerminaleSingleton.shortSleep();
            TerminaleSingleton.aggiornaLog(String.format(
                "\nLe proprietà della stessa terzina riceveranno un bonus di 20$ sull'affitto, per un valore totale di %d$",
                proprieta.getPrezzoPagamento()));
            TerminaleSingleton.longSleep();
		} else {
			// Se non possiede la terzina, resetta il numero di case ed il prezzo di
			// pagamento
			for (Proprieta pr : gI.getMyProprieta(g))
				if (pr.getColore().equals(proprieta.getColore())) {
					pr.setNumCase(0);
					pr.setPrezzoPagamento(pr.getAffittoBase());
				}

			// Se non ho la terzina e ho richiamato il metodo su quellaproprietà,
			// vuol dire che l'ho appena venduta, e non viene toccata dal for precedente
			proprieta.setNumCase(0);
			proprieta.setPrezzoPagamento(proprieta.getAffittoBase());
		}
	}

	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Proprietà".
	 * 
	 * @parag g Il gioctore che si trova sulla proprietà
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	/*@Override
	public void azioni(Giocatore g, Gioco gioco) {
		TabelloneImpl ti = new TabelloneImpl();
		// Recupera la proprietà sulla casella in cui si trova il giocatore
		Proprietà proprietà = (Proprietà) ti.controllaPosizione(g, gioco);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), proprietà));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (proprietà.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println(String.format("\nVuoi comprare la proprietà? (Hai %d$)\n0: Sì \n1: No", g.getPortafoglio()));
				int scelta = TastieraSingleton.prendiInput(0, 1);
				if (scelta == 0) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gioco);
				} else { // if(scelta == 1)
					TastieraSingleton.aggiornaLog(String.format("\n%s non ha acquistato la proprietà", g.getNome()));
				}
			} else {
				// Gestione per giocatore virtuale

				// Se il giocatore virtuale ha abbastanza soldi in più,
				// acquista la proprietà
				if (gi.controlloSoldi(g, proprietà.getPrezzoAcquisto() + 100)) {
					gi.conseguenzaAcquistoProprietà(g, proprietà, gioco);
				} else {
					TastieraSingleton.aggiornaLog(String.format("\n%s non ha acquistato la proprietà", g.getNome()));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la proprietà
			if (!g.getMyProprietà().contains(proprietà)) {
				Giocatore proprietario = trovaProprietario(proprietà, gioco);
				TastieraSingleton
						.aggiornaLog(String.format("\nLa proprietà è posseduta da %s: %s deve pagare un affitto di %d$",
								proprietario.getNome(), g.getNome(), proprietà.getPrezzoPagamento()));
				try {
					gi.paga(g, proprietà.getPrezzoPagamento(), false, gioco);
				} catch (SoldiInsufficientiException e) {
				}
				// Verifica che nè il giocatore nè il proprietario siano in bancarotta
				if (gioco.getGiocatori().contains(proprietario)
						&& gioco.getGiocatori().contains(g)) {
					gi.incassa(proprietario, proprietà.getPrezzoPagamento());
				}
			} else {
				TastieraSingleton.aggiornaLog(String.format("\nLa proprietà è già in possesso di %s", g.getNome()));
			}
		}
	}*/

	/**
	 * Aggiorna il prezzo di pagamento in base al numero di case costruite.
	 * <p>
	 * Il metodo aggiorna l'affitto della proprietà considerando il bonus derivante
	 * dalle case costruite. Il bonus è calcolato come 50 unità per ogni casa
	 * costruita sulla proprietà.
	 * </p>
	 * 
	 * @param g Il giocatore che possiede la proprietà su cui è stata costruita la
	 *          casa
	 * @param p La proprietà sulla quale viene aggiornata l'affitto in base al
	 *          numero di case
	 */
	public void modificaCasa(Giocatore g, Proprieta p) {
		// Calcola il bonus in base al numero di case
		int bonus = p.getNumCase() * 50;

		// Aggiorna il prezzo di pagamento della proprietà con il bonus
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + bonus); // p.getAffittoBase() + 20 è il prezzo della proprietà
																// con terzina, che devi implicitamente avere per
																// costruire una casa

		if (p.getNumCase() > 0)
			TerminaleSingleton.aggiornaLog(String.format(
					"\nA seguito di lavori su %s, la proprietà ha un affitto totale di %d$",
					p.getNome(), p.getPrezzoPagamento()));
		TerminaleSingleton.shortSleep();
	}

	/**
	 * Costruisce una casa su una delle proprietà del giocatore.
	 * <p>
	 * Il metodo consente al giocatore di costruire una casa su una delle sue
	 * proprietà che fa parte di un gruppo di proprietà (terzina) su cui ha già
	 * costruito case. Il giocatore deve possedere la proprietà e avere il numero
	 * sufficiente di fondi per effettuare l'acquisto. Se la proprietà ha già il
	 * numero massimo di case (4), viene sollevata un'eccezione
	 * {@link ProprietàCompletaException}. Se il giocatore non possiede alcuna
	 * terzina su cui costruire, viene sollevata un'eccezione
	 * {@link ProprietàCompletaException}.
	 * </p>
	 *
	 * @param g     Il giocatore su cui costruire la casa
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @throws NoProprietàException       Se il giocatore non possiede proprietà su
	 *                                    cui costruire
	 * @throws ProprietàCompletaException Se la proprietà selezionata ha già il
	 *                                    numero massimo di case
	 */
	public void costruisciCasa(Giocatore g, Gioco gioco) throws NoTerzinaException, SoldiInsufficientiException {
		// Crea la lista di terzine
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		List<Proprieta> terzine = gi.getMyProprieta(g).stream().filter(p -> controllaGruppo(g, p))
				.collect(Collectors.toList());
		// Rimuove quelle che hanno 4 case
		terzine.removeAll(terzine.stream().filter(p -> p.getNumCase() == 4).collect(Collectors.toList()));
		// Ordina in base al numero (cioè al colore)
		//terzine = terzine.stream().sorted(Comparator.comparingInt(Proprietà::getNumero)).collect(Collectors.toList());

		Proprieta proprieta = null;
		int n = 0;

		// Viene scelta la proprietà su cui costruire casa
		if (terzine.isEmpty()) {
			throw new NoTerzinaException("Non hai alcuna terzina su cui costruire case");
		} else {
			// Lista di stringhe contenente le terzine e la possibilità di tornare indietro
			List<String> scelta = terzine.stream().map(Proprieta::toString).collect(Collectors.toList());
			scelta.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			if (!g.getIsVirtuale()) {
				System.out.println("Su quale proprietà vuoi costruire una casa?");
				n = TerminaleSingleton.inputMultiplo(scelta);
				// Torna indietro
				if (n == scelta.size() - 1) {
					return;
				}
			} else {
				UniformRandomProvider casuale = RandomSource.WELL_1024_A.create();
				n = casuale.nextInt(terzine.size());
				if(!gi.controlloSoldi(g, terzine.get(n).getPrezzoCase() + 100))
					throw new SoldiInsufficientiException("");
				TerminaleSingleton.aggiornaLog(String.format("\n\n%s sta costruendo una casa su %s", g.getNome(), terzine.get(n).getNome()));
				TerminaleSingleton.shortSleep();
			}
			proprieta = terzine.get(n);
		}

		// Gestione del pagamento per costruire una casa
		try {
			gi.paga(g, proprieta.getPrezzoCase(), true, gioco);
		} catch (SoldiInsufficientiException e) {
			TerminaleSingleton.aggiornaLog(e.getMessage());
			TerminaleSingleton.longSleep();
			return;
		}
		// Verifica che il giocatore possieda ancora la terzina dopo il pagamento
		if (controllaGruppo(g, proprieta)) {
			proprieta.setNumCase(proprieta.getNumCase() + 1); // Incrementa il numero di case
			TerminaleSingleton.aggiornaLog(String.format("\n%s ha costruito una casa su %s. Numero di case: %d",
					g.getNome(), proprieta.getNome(), proprieta.getNumCase()));
			TerminaleSingleton.shortSleep();
			modificaCasa(g, proprieta);
		} else {
			// Recupera i soldi spesi se il giocatore non possiede più la terzina
			TerminaleSingleton.aggiornaLog(
					"\nNon hai più la terzina della proprietà su cui volevi costruire la casa! Recuperi i soldi per la sua costruzione");
			TerminaleSingleton.shortSleep();
			gi.incassa(g, proprieta.getPrezzoCase());
		}
		
	}
}