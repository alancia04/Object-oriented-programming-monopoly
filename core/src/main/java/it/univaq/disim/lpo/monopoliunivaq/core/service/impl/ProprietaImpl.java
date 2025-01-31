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
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione del servizio per la casella "Proprietà" nel gioco MonopoliUnivaq.
 * 
 */
public class ProprietaImpl extends CasellaProprietaAbstractImpl<Proprieta> implements CasellaProprietaService {

	/**
	 * Verifica se un giocatore possiede tutte le proprietà dello stesso colore
	 * (terzina).
	 * 
	 * @param g         Il giocatore da verificare.
	 * @param proprietà La proprietà di riferimento per il colore.
	 * @return True se il giocatore ha la terzina, false altrimenti.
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
	 * Aggiorna il prezzo di pagamento per le proprietà dello stesso colore di p:
	 * se il giocatore possiede tutta la terzina i prezzi vengono incrementati di 20 unità,
	 * altrimenti tornano all'affitto base. 
	 * 
	 * @param g Il gioctore che possiede la proprietà.
	 * @param p La proprietà di riferimento per il colore.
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
	 * Aggiorna il prezzo di pagamento in base al numero di case costruite.
	 * <p>
	 * Il metodo aggiorna l'affitto della proprietà considerando il bonus derivante
	 * dalle case costruite. Il bonus è calcolato come 50 unità per ogni casa
	 * costruita sulla proprietà.
	 * </p>
	 * 
	 * @param g Il giocatore che possiede la proprietà su cui è stata costruita la
	 *          casa.
	 * @param p La proprietà sulla quale viene aggiornata l'affitto in base al
	 *          numero di case.
	 */
	public void modificaCasa(Giocatore g, Proprieta p) {
		// Calcola il bonus in base al numero di case
		int bonus = p.getNumCase() * 50;

		// Aggiorna il prezzo di pagamento della proprietà con il bonus
		p.setPrezzoPagamento(p.getAffittoBase() + 20 + bonus);

		if (p.getNumCase() > 0)
			TerminaleSingleton.aggiornaLog(String.format(
					"\nA seguito di lavori su %s, la proprietà ha un affitto totale di %d$",
					p.getNome(), p.getPrezzoPagamento()));
		TerminaleSingleton.shortSleep();
	}

	/**
	 * Costruisce una casa su una delle proprietà del giocatore.
	 * <p>
	 * Il metodo consente al giocatore di costruire una casa su una delle
	 * proprietà che fa parte di un gruppo di proprietà (terzina), per un massimo di 
	 * 4 case su ogni proprietà.
	 * </p>
	 * <p>
	 * Il giocatore deve possedere la proprietà e avere il numero
	 * sufficiente di fondi per effettuare l'acquisto.
	 * </p>
	 *
	 * @param g     Il giocatore su cui costruire la casa.
	 * @param gioco L'istanza del gioco corrente.
	 * @throws NoTerzinaException       	Se il giocatore non possiede nessuna terzina.
	 * @throws SoldiInsufficientiException	Se il giocatore non possiede abbastanza soldi.
	 */
	public void costruisciCasa(Giocatore g, Gioco gioco) throws NoTerzinaException, SoldiInsufficientiException {
		// Crea la lista di terzine
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		List<Proprieta> terzine = gi.getMyProprieta(g).stream().filter(p -> controllaGruppo(g, p))
				.collect(Collectors.toList());
		// Rimuove quelle che hanno 4 case
		terzine.removeAll(terzine.stream().filter(p -> p.getNumCase() == 4).collect(Collectors.toList()));
		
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
				System.out.println(String.format("Su quale proprietà vuoi costruire una casa? (Hai %d$)", g.getPortafoglio()));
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