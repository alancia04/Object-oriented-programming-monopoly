package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaTerzine;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModRisposte;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class UmanoImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * Questo metodo permette ad un giocatore umano di decidere cosa fare dopo aver
	 * lanciato i dadi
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
		int scelta = TastieraSingleton.inputMultiplo(list);

		switch (scelta) {
		case 0: { // Costruisci case
			ProprietaImpl pi = new ProprietaImpl();
			try {
				pi.costruisciCasa(g, gioco);
			} catch (NoTerzinaException | SoldiInsufficientiException e) {
				System.out.println(e.getMessage());
			}
			break;
		}
		case 1: { // Fai scambi
			try {
				propostaScambio(g, gioco);
			} catch (NoProprietaException e) {
				System.out.println(e.getMessage());
			}
			break;
		}
		case 2: { // Visualizza giocatore
			System.out.println("Quale giocatore vuoi visualizzare?");
			list.clear();
			list = gioco.getGiocatori().stream().map(Giocatore::getNome).collect(Collectors.toList());
			int n = TastieraSingleton.inputMultiplo(list);
			Giocatore view = gioco.getGiocatori().get(n);
			System.out.println("\n" + (" -").repeat(20));
			System.out.println(view); // Stampa tutto tramite toString
			System.out.println("\n" + (" -").repeat(20));
			break;
		}
		case 3: { // Visualizza stato partita
			GiocoImpl gimpl = new GiocoImpl();
			gimpl.statoGioco(gioco);
			break;
		}
		case 4: { // Salva partita
			GiocoImpl gimpl = new GiocoImpl();
			gimpl.salvaPartita(gioco);
			break;
		}
		case 5: { // Leggi log
			TastieraSingleton.leggiLog(gioco.getLog());
			break;
		}
		case 6: { // Passa il turno
			return;
		}
		case 7: { // Abbandona
			bancarotta(g, gioco);
			TastieraSingleton.aggiornaLog(String.format("\nTutte le sue proprietà"
					+ " torneranno disponibili sul tabellone\n"));
			return;
		}
		}
		mosseTurno(g, gioco);
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare un altro giocatore, se non si dispone di
	 * alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException {
		CaselleProprietaService impl = null;

		while (!controlloSoldi(g, costo)) {
			if (g.getMyProprieta().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				throw new NoProprietaException(String.format("\n%s non hai proprietà da vendere!", g.getNome()));

			} else {
				System.out.println(String.format(
						"\nTi servono ancora %d$ \n - Inserisci il numero associato alla proprietà che vuoi vendere - ",
						costo - g.getPortafoglio()));
				int cont = 0;
				HashMap<Integer, CaselleProprieta> mappa = new HashMap<>();
				// Ordina le proprietà del giocatore per numero
				for (Proprieta p : g.getMyProprieta()) {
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
				for (Servizi s : g.getMyServizi()) {
					System.out.println(String.format("%d: %s, dalla quale ricevi %d$", cont, s.getNome(),
							(s.getPrezzoAcquisto() / 2)));
					mappa.put(cont++, s);
				}
				int casoServ = cont;
				for (Stazioni s : g.getMyStazioni()) {
					System.out.println(String.format("%d: %s, dalla quale ricevi %d$", cont, s.getNome(),
							(s.getPrezzoAcquisto() / 2)));
					mappa.put(cont++, s);
				}
				int n = TastieraSingleton.prendiInput(0, cont);
				CaselleProprieta daVendere = mappa.get(n);

				// Vendi una proprietà
				if (n < casoProp) {
					ProprietaImpl pI = new ProprietaImpl();
					Proprieta propScelta = g.getMyProprieta().get(n);

					// Vendi 1 casa su quella proprietà
					if ((propScelta.getNumCase() >= 1)) {
						TastieraSingleton.aggiornaLog(
								String.format("\n%s ha demolito una casa su %s", g.getNome(), propScelta.getNome()));

						propScelta.setNumCase(propScelta.getNumCase() - 1);
						pI.modificaCasa(g, propScelta);
						incassa(g, propScelta.getPrezzoCase() / 2);
						continue; // Vai al prossimo ciclo

					} else { // numCase == 0, stai vendendo la proprietà effettiva
						ProprietaImpl p = new ProprietaImpl();
						if (p.controllaGruppo(g, propScelta)) {
							String terzina = ListaTerzine.getNomeTerzina(propScelta.getValEnum().getColor());
							TastieraSingleton.aggiornaLog(String.format("%s ha perso la terzina di %s!"
									+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
									g.getNome(), terzina));
						}
						
						g.getMyProprieta().remove(daVendere);
						impl = new ProprietaImpl();

					}
					// Vendi un servizio
				} else if (n < casoServ) {
					g.getMyServizi().remove(daVendere);
					impl = new ServiziImpl();
					// Vendi una stazione
				} else {
					g.getMyStazioni().remove(daVendere);
					impl = new StazioniImpl();
				}

				TastieraSingleton.aggiornaLog(
						String.format("\n%s ha venduto %s e la proprietà è tornata disponibile sul tabellone\n", g.getNome(), daVendere.getNome()));
				incassa(g, daVendere.getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
				impl.aggiornaPrezzo(g, daVendere);
			}
		}
		try {
			paga(g, costo, false, gioco);
		} catch (SoldiInsufficientiException e) {
		}
	}

	/**
	 * Questo metodo permette ad un giocatore umano di proporre uno scambio ad un
	 * altro giocatore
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
		int n = TastieraSingleton.inputMultiplo(giocatori);
		if (n == giocatori.size() - 1) {
			return;
		}
		Giocatore gScambio = list.get(n);

		System.out.println("Cosa vuoi fare?");
		List<String> listaMod = new ArrayList<>();
		for (ModScambi m : ModScambi.values())
			listaMod.add(m.toString());

		n = TastieraSingleton.inputMultiplo(listaMod);
		ModScambi mod = ModScambi.values()[n];

		// Eccezione se g non ha proprietà da scambiare o vendere
		if (mod != ModScambi.COMPRARE && g.getMyProprieta().isEmpty() && g.getMyStazioni().isEmpty()
				&& g.getMyServizi().isEmpty())
			throw new NoProprietaException("Non hai proprietà da vendere o scambiare");

		// Eccezione se gScambio non ha proprietà e vuoi comprare o scambiare da lui
		if (mod != ModScambi.VENDERE && gScambio.getMyProprieta().isEmpty() && gScambio.getMyStazioni().isEmpty()
				&& gScambio.getMyServizi().isEmpty())
			throw new NoProprietaException("Il giocatore scelto non ha proprietà da vendere o scambiare");

		List<CaselleProprieta> gListaTot = new ArrayList<>();
		gListaTot.addAll(g.getMyProprieta());
		gListaTot.addAll(g.getMyStazioni());
		gListaTot.addAll(g.getMyServizi());
		List<CaselleProprieta> gScambioListaTot = new ArrayList<>();
		gScambioListaTot.addAll(gScambio.getMyProprieta());
		gScambioListaTot.addAll(gScambio.getMyStazioni());
		gScambioListaTot.addAll(gScambio.getMyServizi());
		
		if (mod == ModScambi.VENDERE) {
			if (g.getMyProprieta().isEmpty() && g.getMyStazioni().isEmpty() && g.getMyServizi().isEmpty())
				throw new NoProprietaException("\nNon hai proprietà da vendere!");
			System.out.println("Quale proprietà vuoi vendere?");
			List<String> scelteMieProprietà = gListaTot.stream().map(CaselleProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TastieraSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CaselleProprieta pProposta = gListaTot.get(n);

			int sRichiesti;
			System.out.println(String.format("Quanti soldi vuoi richiedere? (Il giocatore %s ha %d$)",
					gScambio.getNome(), gScambio.getPortafoglio()));
			sRichiesti = TastieraSingleton.prendiInput(1, Integer.MAX_VALUE);
			getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, sRichiesti, pProposta,
					null, gioco);

		} else if (mod == ModScambi.COMPRARE) {
			System.out.println("Quale proprietà vuoi comprare?");
			List<String> scelteProprietàScambio = gScambioListaTot.stream().map(CaselleProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TastieraSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CaselleProprieta pRichiesta = gScambioListaTot.get(n);

			int sProposti;
			System.out.println(String.format("Quanti soldi offri? (hai %d$)", g.getPortafoglio()));
			sProposti = TastieraSingleton.prendiInput(1, g.getPortafoglio());
			getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, sProposti, 0, null,
					pRichiesta, gioco);

		} else if (mod == ModScambi.SCAMBIARE) {
			System.out.println(String.format("Quale proprietà vuoi da %s ?", gScambio.getNome()));
			List<String> scelteProprietàScambio = gScambioListaTot.stream().map(CaselleProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TastieraSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CaselleProprieta pRichiesta = gScambioListaTot.get(n);

			System.out.println("Quale proprietà offri?");
			List<String> scelteMieProprietà = gListaTot.stream().map(CaselleProprieta::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TastieraSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CaselleProprieta pProposta = gListaTot.get(n);

			getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, 0, pProposta, pRichiesta,
					gioco);
		}
	}

	/**
	 * Questo metodo permette ad un giocatore umano di rispondere ad uno scambio che
	 * gli è stato proposto da un altro giocatore
	 */
	@Override
	public <T extends CaselleProprieta> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario,
			int sProposta, int sRichiesta, T pProposta, T pRichiesta, Gioco gioco) {
		// mittente è il giocatore che lancia la proposta,
		// destinatario è quello che la riceve e che ora deve rispondere

		StringBuilder sb = new StringBuilder();
		sb.append("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~ \n");
		sb.append(String.format("\nMittente: %s \nDestinatario: %s", mittente.getNome(), destinatario.getNome()));
		sb.append(String.format("\nProposta: %s \nRichiesta: %s\n",
				((sProposta == 0) ? pProposta.getNome() : sProposta + "$"),
				((sRichiesta == 0) ? pRichiesta.getNome() : sRichiesta + "$")));
		TastieraSingleton.aggiornaLog(sb.toString());

		System.out.println(String.format("\n%s, cosa vuoi fare?", destinatario.getNome()));
		List<String> list = new ArrayList<>();
		for (ModRisposte m : ModRisposte.values())
			list.add(m.toString());
		int n = TastieraSingleton.inputMultiplo(list);
		ModRisposte modRisposta = ModRisposte.values()[n];
		if (modRisposta == ModRisposte.RIFIUTO) {
			TastieraSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", destinatario.getNome()));
			return;
		} else {

			if (mod == ModScambi.VENDERE) { // Cioè destinatario deve comprare

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(mod, mittente, destinatario, 0, sRichiesta, pProposta, null, gioco);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la sua proprietà?");
					int rilancio = TastieraSingleton.prendiInput(0, destinatario.getPortafoglio());
					getUmanoVirtualeImpl(mittente).rispostaScambio(ModScambi.COMPRARE, destinatario,
							mittente, rilancio, 0, null, pProposta, gioco);
				}

			} else if (mod == ModScambi.COMPRARE) { // Cioè destinataio deve vendere

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(mod, mittente, destinatario, sProposta, 0, null, pRichiesta, gioco);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la tua proprietà?");
					int rilancio = TastieraSingleton.prendiInput(0, mittente.getPortafoglio());
					getUmanoVirtualeImpl(mittente).rispostaScambio(ModScambi.VENDERE, destinatario,
							mittente, 0, rilancio, pRichiesta, null, gioco);
				}

			} else if (mod == ModScambi.SCAMBIARE) {

				if (modRisposta == ModRisposte.ACCETTO) {
					risoluzioneScambio(mod, mittente, destinatario, 0, 0, pProposta, pRichiesta, gioco);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println(String.format("Quale proprietà vuoi da %s in cambio di %s", mittente.getNome(),
							pRichiesta.getNome()));
					List<CaselleProprieta> listaTot = new ArrayList<>();
					listaTot.addAll(mittente.getMyProprieta());
					listaTot.addAll(mittente.getMyStazioni());
					listaTot.addAll(mittente.getMyServizi());
					n = TastieraSingleton.inputMultiplo(listaTot);
					CaselleProprieta pRilancio = listaTot.get(n);

					getUmanoVirtualeImpl(mittente).rispostaScambio(mod, destinatario, mittente, 0, 0,
							pRichiesta, pRilancio, gioco);
				}

			}
		}

	}

}