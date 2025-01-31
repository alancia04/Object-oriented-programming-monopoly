package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Scambio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModRisposte;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione della classe "UmanoImpl", che estende la classe astratta {@link GiocatoreAbstractImpl}.
 * <p>
 * Questa classe gestisce le azioni del giocatore umano nel gioco.
 * </p>
 * 
 */
public class UmanoImpl extends GiocatoreAbstractImpl {
	
	/**
	 * Gestisce le mosse del turno del giocatore.
	 * <p>
	 * Questo metodo viene utilizzato per eseguire le azioni del giocatore nel corso del suo turno
	 * dopo essersi spostato sul tabellone e aver interagito con le caselle. Il giocatore può: 
	 * - Costruire una casa su una proprietà;
	 * - Proporre uno scambio;
	 * - Visualizzare lo stato di un giocatore;
	 * - Visualizzare lo stato della partita;
	 * - Salvare la partita;
	 * - Leggere il log della partita;
	 * - Passare il turno;
	 * - Abbandona la partita.
	 * </p>
	 * 
	 * @param g Giocatore che sta eseguendo il turno.
	 * @param gioco L'istanza del gioco corrente.
	 */
	@Override
	public void mosseTurno(Giocatore g, Gioco gioco) {
		// Potresti essere eliminato dopo aver effettuato scambi o aver comprato case
		if (!gioco.getGiocatori().contains(g)) {
			return;
		}
		// Verifica se g è l'unico giocatore rimasto
		// (per evitare che continui il mosseTurno, quando tutti gli altri giocatori
		// sono stati eliminati nel turno di g)
		if (gioco.getGiocatori().size() == 1 && gioco.getGiocatori().contains(g)) {
			return;
		}

		System.out.println("\n\nQuale mossa vuoi fare?");
		List<String> list = new ArrayList<>();
		list.add("Costruire una casa su una proprietà");
		list.add("Proporre uno scambio");
		list.add("Visualizzare lo stato di un giocatore");
		list.add("Visualizzare lo stato della partita");
		list.add("Salvare la partita");
		list.add("Leggere il log della partita");
		list.add("Passare il turno");
		list.add("Abbandona la partita");
		int scelta = TerminaleSingleton.inputMultiplo(list);

		switch (scelta) {
		case 0: { // Costruisci case
			ProprietaImpl pi = new ProprietaImpl();
			try {
				pi.costruisciCasa(g, gioco);
			} catch (NoTerzinaException | SoldiInsufficientiException e) {
				System.out.println(e.getMessage());
				TerminaleSingleton.longSleep();
			}
			break;
		}
		case 1: { // Fai scambi
			try {
				propostaScambio(g, gioco);
			} catch (NoProprietaException e) {
				System.out.println(e.getMessage());
				TerminaleSingleton.longSleep();
			}
			break;
		}
		case 2: { // Visualizza giocatore
			System.out.println("Quale giocatore vuoi visualizzare?");
			list.clear();
			list = gioco.getGiocatori().stream().map(Giocatore::getNome).collect(Collectors.toList());
			int n = TerminaleSingleton.inputMultiplo(list);
			Giocatore view = gioco.getGiocatori().get(n);
			TerminaleSingleton.aCapo();
			System.out.println("\n" + (" -").repeat(20));
			System.out.println(view); // Stampa tutto tramite toString
			System.out.println("\n" + (" -").repeat(20));
			break;
		}
		case 3: { // Visualizza stato partita
			GiocoImpl gimpl = new GiocoImpl();
			TerminaleSingleton.aCapo();
			gimpl.statoGioco(gioco);
			break;
		}
		case 4: { // Salva partita
			GiocoImpl gimpl = new GiocoImpl();
			gimpl.salvaPartita(gioco);
			break;
		}
		case 5: { // Leggi log
			TerminaleSingleton.aCapo();
			TerminaleSingleton.leggiLog(gioco.getLog());
			break;
		}
		case 6: { // Passa il turno
			return;
		}
		case 7: { // Abbandona
			bancarotta(g, gioco);
			TerminaleSingleton.aggiornaLog(String.format("\nTutte le sue proprietà"
					+ " torneranno disponibili sul tabellone\n"));
			TerminaleSingleton.shortSleep();
			return;
		}
		}
		mosseTurno(g, gioco);
	}

	/**
	 * Gestisce la vendita di una casella Proprietà nel caso in cui un giocatore sia a corto
	 * di soldi e deve effettuare un pagamento; se non ha abbastanza proprietà da vendere
	 * e non riesce a pagare l'ammontare, viene eliminato dalla partita. 
	 * 
	 * @param g 	Il giocatore che sta vendendo la proprietà.
	 * @param costo La somma di denaro ricevuta dalla vendita.
	 * @param gioco L'istanza del gioco corrente.
	 * @throws NoProprietaException Se il giocatore non possiede caselle Proprietà da vendere.
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException {
		while (!controlloSoldi(g, costo)) {
			if (g.getMyCaselle().isEmpty()) {
				throw new NoProprietaException(String.format("\n%s non ha proprietà da vendere!", g.getNome()));

			} else {
				System.out.println(String.format(
						"\nTi servono ancora %d$ \n - Inserisci il numero associato alla proprietà che vuoi vendere - ",
						costo - g.getPortafoglio()));
				int cont = 0;
				HashMap<Integer, CasellaProprieta> mappa = new HashMap<>();
				// Ordina le proprietà del giocatore per numero
				for (Proprieta p : getMyProprieta(g)) {
					if (p.getNumCase() == 0) {
						System.out.println(String.format("%d: %s, dalla quale ricevi %d$", cont, p.getNome(),
								(p.getPrezzoAcquisto() / 2)));
						mappa.put(cont++, p);
					} else { // p.getNumCase > 0
						System.out.println(String.format("%d: %s, ha %d casa/e e riceverai %d$ vendendo 1 casa", cont,
								p.getNome(), p.getNumCase(), (p.getPrezzoCase() / 2)));
						mappa.put(cont++, p);
					}
				}
				int casoProp = cont;
				for (Servizio s : getMyServizi(g)) {
					System.out.println(String.format("%d: %s, dalla quale ricevi %d$", cont, s.getNome(),
							(s.getPrezzoAcquisto() / 2)));
					mappa.put(cont++, s);
				}
				for (Stazione s : getMyStazioni(g)) {
					System.out.println(String.format("%d: %s, dalla quale ricevi %d$", cont, s.getNome(),
							(s.getPrezzoAcquisto() / 2)));
					mappa.put(cont++, s);
				}
				int n = TerminaleSingleton.prendiInput(0, cont);
				CasellaProprieta daVendere = mappa.get(n);

				// Vendi una proprietà
				if (n < casoProp) {
					Proprieta p = (Proprieta) daVendere;

					// Vendi 1 casa su quella proprietà
					if ((p.getNumCase() >= 1)) {
						ProprietaImpl pI = new ProprietaImpl();
						TerminaleSingleton.aggiornaLog(
								String.format("\n%s ha demolito una casa su %s", g.getNome(), p.getNome()));
						TerminaleSingleton.shortSleep();

						p.setNumCase(p.getNumCase() - 1);
						pI.modificaCasa(g, p);
						incassa(g, p.getPrezzoCase() / 2);
						continue; // Vai al prossimo ciclo

					} // se numCase == 0, vai avanti
				}

				TerminaleSingleton.aggiornaLog(
						String.format("\n%s ha venduto %s e la proprietà è tornata disponibile sul tabellone\n", g.getNome(), daVendere.getNome()));
				TerminaleSingleton.shortSleep();
				incassa(g, daVendere.getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
				GiocatoreServiceFactory.getGiocatoreService(g.getClass()).aggiungiProprieta(g, daVendere, false);
			}
		}
		try {
			paga(g, costo, false, gioco);
		} catch (SoldiInsufficientiException e) {
		}
	}

	/**
	 * Gestisce la proposta di uno scambio di caselle Proprietà.
	 * <p>
	 * Questo metodo permette al giocatore di proporre uno scambio di casella Proprietà
	 * con un altro giocatore durante la partita. Le possibilità sono:
	 * - Comprare da altri giocatori offrendo soldi;
	 * - Vendere ad altri giocatori chiedendo soldi;
	 * - Scambiare con altri giocatori offrendo una propria proprietà.
	 * </p>
	 * 
	 * @param g Il giocatore che sta proponendo lo scambio.
	 * @param gioco L'istanza del gioco corrente. 
	 * @throws NoProprietaException Se il giocatore non ha caselle Proprietà da scambiare.
	 */
	@Override
	public void propostaScambio(Giocatore g, Gioco gioco) throws NoProprietaException {
		System.out.println(String.format("%s, scegli con chi effettuare lo scambio", g.getNome()));
		List<Giocatore> list = new ArrayList<>();
		list.addAll(gioco.getGiocatori());
		list.remove(g); // Non si possono fare scambi con se stessi
		// Aggiungi l'opzione per tornare indietro
		List<String> giocatori = list.stream().map(Giocatore::getNome).collect(Collectors.toList());
		giocatori.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
		int n = TerminaleSingleton.inputMultiplo(giocatori);
		if (n == giocatori.size() - 1) {
			return;
		}
		Giocatore gScambio = list.get(n);

		System.out.println("Cosa vuoi fare?");
		List<String> listaMod = new ArrayList<>();
		for (ModScambi m : ModScambi.values())
			listaMod.add(m.toString());

		n = TerminaleSingleton.inputMultiplo(listaMod);
		ModScambi mod = ModScambi.values()[n];

		// Eccezione se g non ha proprietà da scambiare o vendere
		if (mod != ModScambi.COMPRARE && g.getMyCaselle().isEmpty())
			throw new NoProprietaException("Non hai proprietà da vendere o scambiare");
		TerminaleSingleton.shortSleep();

		// Eccezione se gScambio non ha proprietà e vuoi comprare o scambiare da lui
		if (mod != ModScambi.VENDERE && gScambio.getMyCaselle().isEmpty())
			throw new NoProprietaException("Il giocatore scelto non ha proprietà da vendere o scambiare");
		TerminaleSingleton.shortSleep();

		List<CasellaProprieta> gListaTot = new ArrayList<>();
		gListaTot.addAll(getMyProprieta(g));
		gListaTot.addAll(getMyStazioni(g));
		gListaTot.addAll(getMyServizi(g));
		List<CasellaProprieta> gScambioListaTot = new ArrayList<>();
		gScambioListaTot.addAll(getMyProprieta(gScambio));
		gScambioListaTot.addAll(getMyStazioni(gScambio));
		gScambioListaTot.addAll(getMyServizi(gScambio));
		
		if (mod == ModScambi.VENDERE) {
			if (g.getMyCaselle().isEmpty())
				throw new NoProprietaException("\nNon hai proprietà da vendere!");
			TerminaleSingleton.shortSleep();
			System.out.println("Quale proprietà vuoi vendere?");
			List<String> scelteMieProprietà = gListaTot.stream().map(CasellaProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TerminaleSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CasellaProprieta pProposta = gListaTot.get(n);

			int sRichiesti;
			System.out.println(String.format("Quanti soldi vuoi richiedere? (Il giocatore %s ha %d$)",
					gScambio.getNome(), gScambio.getPortafoglio()));
			sRichiesti = TerminaleSingleton.prendiInput(1, Integer.MAX_VALUE);
			GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(mod, g, gScambio, 0, sRichiesti, pProposta, null, gioco));

		} else if (mod == ModScambi.COMPRARE) {
			System.out.println("Quale proprietà vuoi comprare?");
			List<String> scelteProprietàScambio = gScambioListaTot.stream().map(CasellaProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TerminaleSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CasellaProprieta pRichiesta = gScambioListaTot.get(n);

			int sProposti;
			System.out.println(String.format("Quanti soldi offri? (hai %d$)", g.getPortafoglio()));
			sProposti = TerminaleSingleton.prendiInput(1, g.getPortafoglio());
			GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(mod, g, gScambio, sProposti, 0 , null, pRichiesta, gioco));

		} else if (mod == ModScambi.SCAMBIARE) {
			System.out.println(String.format("Quale proprietà vuoi da %s ?", gScambio.getNome()));
			List<String> scelteProprietàScambio = gScambioListaTot.stream().map(CasellaProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TerminaleSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CasellaProprieta pRichiesta = gScambioListaTot.get(n);

			System.out.println("Quale proprietà offri?");
			List<String> scelteMieProprietà = gListaTot.stream().map(CasellaProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TerminaleSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CasellaProprieta pProposta = gListaTot.get(n);

			GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(mod, g, gScambio, 0, 0, pProposta, pRichiesta,
					gioco));
		}
	}

	/**
	 * Gestisce la risposta a una proposta di scambio.
	 * <p>
	 * Questo metodo elabora una proposta di scambio tra due giocatori, le possibilità sono:
	 * - Accettare e concludere lo scambio;
	 * - Rifiutare e concludere lo scambio;
	 * - Rilanciare continuando lo scambio con l'altro giocatore. 
	 * </p>
	 * 
	 * @param s Lo scambio a cui rispondere.
	 */
	@Override
	public void rispostaScambio(Scambio s) {
		// mittente è il giocatore che lancia la proposta,
		// destinatario è quello che la riceve e che ora deve rispondere

		System.out.println("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~");
		TerminaleSingleton.longSleep();
		System.out.println(String.format("\nMittente: %s \nDestinatario: %s", s.getMittente().getNome(), s.getDestinatario().getNome()));
		TerminaleSingleton.shortSleep();
		System.out.println(String.format("\nProposta: %s \nRichiesta: %s\n",
				((s.getsProposta() == 0) ? s.getpProposta().getNome() : s.getsProposta() + "$"),
				((s.getsRichiesta() == 0) ? s.getpRichiesta().getNome() : s.getsRichiesta() + "$")));
		TerminaleSingleton.shortSleep();

		System.out.println(String.format("\n%s, cosa vuoi fare?", s.getDestinatario().getNome()));
		List<String> list = new ArrayList<>();
		for (ModRisposte m : ModRisposte.values())
			list.add(m.toString());
		int n = TerminaleSingleton.inputMultiplo(list);
		ModRisposte modRisposta = ModRisposte.values()[n];
		if (modRisposta == ModRisposte.RIFIUTO) {
			TerminaleSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", s.getDestinatario().getNome()));
			TerminaleSingleton.longSleep();
			return;
		} else {

			if (s.getMod() == ModScambi.VENDERE) { // Cioè destinatario deve comprare

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(new Scambio(s.getMod(), s.getMittente(), s.getDestinatario(), 0, s.getsRichiesta(), s.getpProposta(), null, s.getGioco()));
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la sua proprietà?");
					int rilancio = TerminaleSingleton.prendiInput(0, s.getDestinatario().getPortafoglio());
					GiocatoreServiceFactory.getGiocatoreService(s.getMittente().getClass()).rispostaScambio(new Scambio(ModScambi.COMPRARE, s.getDestinatario(),
							s.getMittente(), rilancio, 0, null, s.getpProposta(), s.getGioco()));
				}

			} else if (s.getMod() == ModScambi.COMPRARE) { // Cioè destinataio deve vendere

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(new Scambio(s.getMod(), s.getMittente(), s.getDestinatario(), s.getsProposta(), 0, null, s.getpRichiesta(), s.getGioco()));
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la tua proprietà?");
					int rilancio = TerminaleSingleton.prendiInput(0, s.getMittente().getPortafoglio());
					GiocatoreServiceFactory.getGiocatoreService(s.getMittente().getClass()).rispostaScambio(new Scambio(ModScambi.VENDERE, s.getDestinatario(),
							s.getMittente(), 0, rilancio, s.getpRichiesta(), null, s.getGioco()));
				}

			} else if (s.getMod() == ModScambi.SCAMBIARE) {

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(new Scambio(s.getMod(), s.getMittente(), s.getDestinatario(), 0, 0, s.getpProposta(), s.getpRichiesta(), s.getGioco()));
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println(String.format("Quale proprietà vuoi da %s in cambio di %s", s.getMittente().getNome(),
							s.getpRichiesta().getNome()));
					List<CasellaProprieta> listaTot = s.getMittente().getMyCaselle();
					n = TerminaleSingleton.inputMultiplo(listaTot);
					CasellaProprieta pRilancio = listaTot.get(n);

					GiocatoreServiceFactory.getGiocatoreService(s.getMittente().getClass()).rispostaScambio(new Scambio(s.getMod(), s.getDestinatario(), s.getMittente(), 0, 0,
							s.getpRichiesta(), pRilancio, s.getGioco()));
				}

			}
		}

	}

}