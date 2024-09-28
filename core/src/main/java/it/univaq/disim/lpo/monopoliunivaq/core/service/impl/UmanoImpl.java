package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModRisposte;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;

public class UmanoImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * Questo metodo permette ad un giocatore umano di decidere cosa fare dopo aver
	 * lanciato i dadi
	 */
	@Override
	public void mosseTurno(Giocatore g, GiocoImpl gimpl) {
		UmanoImpl uI = new UmanoImpl();
		// Potresti essere eliminato dopo aver effettuato scambi o aver comprato case
		if (!gimpl.getGioco().getGiocatori().contains(g)) {
			return;
		}
		// Verifica se g è l'unico giocatore rimasto
		// (per evitare che continui il mosseTurno, quando tutti gli altri giocatori
		// sono stati eliminati nel turno di g)
		if (gimpl.getGioco().getGiocatori().size() == 1 && gimpl.getGioco().getGiocatori().contains(g)) {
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
			ProprietàImpl pi = new ProprietàImpl();
			try {
				pi.costruisciCasa(g, gimpl);
			} catch (NoTerzinaException | SoldiInsufficientiException e) {
				System.out.println(e.getMessage());
			}
			break;
		}
		case 1: { // Fai scambi
			try {
				uI.propostaScambio(g, gimpl);
			} catch (NoProprietàException e) {
				System.out.println(e.getMessage());
			}
			break;
		}
		case 2: { // Visualizza giocatore
			System.out.println("Quale giocatore vuoi visualizzare?");
			list.clear();
			list = gimpl.getGioco().getGiocatori().stream().map(Giocatore::getNome).collect(Collectors.toList());
			int n = TastieraSingleton.inputMultiplo(list);
			Giocatore view = gimpl.getGioco().getGiocatori().get(n);
			System.out.println(String.format("\n- - - - - - - - - - - - - - - - - - - - -"));
			System.out.println(view); // Stampa tutto tramite toString
			uI.stampaProprietà(view);
			System.out.println(String.format("\n- - - - - - - - - - - - - - - - - - - - -"));
			break;
		}
		case 3: { // Visualizza stato partita
			System.out.println(gimpl.getGioco());
			break;
		}
		case 4: { // Salva partita
			gimpl.salvaPartita();
			break;
		}
		case 5: { // Leggi log
			TastieraSingleton.leggiLog(gimpl.getGioco().getLog());
			break;
		}
		case 6: { // Passa il turno
			return;
		}
		case 7: {
			uI.bancarotta(gimpl, g);
			return;
		}
		}
		mosseTurno(g, gimpl);
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare un altro giocatore, se non si dispone di
	 * alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException {
		GiocatoreImpl gI = new GiocatoreImpl();
		CaselleProprietàService impl = null;

		while (g.getPortafoglio() < costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				throw new NoProprietàException(String.format("\n%s non hai proprietà da vendere!", g.getNome()));

			} else {
				System.out.println(String.format(
						"\nTi servono ancora %d$ \n - Inserisci il numero associato alla proprietà che vuoi vendere - ",
						costo - g.getPortafoglio()));
				int cont = 0;
				HashMap<Integer, CaselleProprietà> mappa = new HashMap<>();
				// Ordina le proprietà del giocatore per numero
				List<Proprietà> proprietàOrdinate = new ArrayList<>(g.getMyProprietà());
				proprietàOrdinate.sort((p1, p2) -> Integer.compare(p1.getNumero(), p2.getNumero()));
				for (Proprietà p : proprietàOrdinate) {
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
				CaselleProprietà daVendere = mappa.get(n);

				// Vendi una proprietà
				if (n < casoProp) {
					ProprietàImpl pI = new ProprietàImpl();
					Proprietà propScelta = proprietàOrdinate.get(n);

					// Vendi 1 casa su quella proprietà
					if ((propScelta.getNumCase() >= 1)) {
						TastieraSingleton.aggiornaLog(
								String.format("\n%s ha demolito una casa su %s", g.getNome(), propScelta.getNome()));

						propScelta.setNumCase(proprietàOrdinate.get(n).getNumCase() - 1);
						pI.modificaCasa(g, proprietàOrdinate.get(n));
						gI.incassa(g, proprietàOrdinate.get(n).getPrezzoCase() / 2);
						continue; // Vai al prossimo ciclo

					} else { // numCase == 0, stai vendendo la proprietà effettiva
						ProprietàImpl p = new ProprietàImpl();
						if (p.controllaGruppo(g, propScelta))
							TastieraSingleton.aggiornaLog(String.format("%s ha perso la terzina di %s!"
									+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
									g.getNome(), daVendere.getNome()));

						g.getMyProprietà().remove(daVendere);
						impl = new ProprietàImpl();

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
				gI.incassa(g, daVendere.getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
				impl.aggiornaPrezzo(g, daVendere);
			}
		}
		try {
			gI.paga(g, costo, gimpl, false);
		} catch (SoldiInsufficientiException e) {
		}
	}

	/**
	 * Questo metodo permette ad un giocatore umano di proporre uno scambio ad un
	 * altro giocatore
	 */
	@Override
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException {
		System.out.println(String.format("%s, scegli con chi effettuare lo scambio", g.getNome()));
		List<Giocatore> list = new ArrayList<>();
		list.addAll(gimpl.getGioco().getGiocatori());
		list.remove(g); // Non si possono fare scambi con se stessi
		// Aggiungi l'opzione per tornare indietro
		List<String> giocatori = list.stream().map(Giocatore::getNome).collect(Collectors.toList());
		giocatori.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
		int n = TastieraSingleton.inputMultiplo(giocatori);
		if (n == giocatori.size() - 1) {
			return;
		}
		Giocatore gScambio = list.get(n);
		// Ordina le proprietà del giocatore per numero
		List<Proprietà> proprietàOrdinate = new ArrayList<>(g.getMyProprietà());
		proprietàOrdinate.sort((p1, p2) -> Integer.compare(p1.getNumero(), p2.getNumero()));

		// Ordina le proprietà del giocatore di scambio per numero
		List<Proprietà> proprietàScambioOrdinate = new ArrayList<>(gScambio.getMyProprietà());
		proprietàScambioOrdinate.sort((p1, p2) -> Integer.compare(p1.getNumero(), p2.getNumero()));

		System.out.println("Cosa vuoi fare?");
		List<String> listaMod = new ArrayList<>();
		for (ModScambi m : ModScambi.values())
			listaMod.add(m.toString());

		n = TastieraSingleton.inputMultiplo(listaMod);
		ModScambi mod = ModScambi.values()[n];

		// Eccezione se g non ha proprietà da scambiare o vendere
		if (mod != ModScambi.COMPRARE && g.getMyProprietà().isEmpty() && g.getMyStazioni().isEmpty()
				&& g.getMyServizi().isEmpty())
			throw new NoProprietàException("Non hai proprietà da vendere o scambiare");

		// Eccezione se gScambio non ha proprietà e vuoi comprare o scambiare da lui
		if (mod != ModScambi.VENDERE && gScambio.getMyProprietà().isEmpty() && gScambio.getMyStazioni().isEmpty()
				&& gScambio.getMyServizi().isEmpty())
			throw new NoProprietàException("Il giocatore scelto non ha proprietà da vendere o scambiare");

		if (mod == ModScambi.VENDERE) {
			if (g.getMyProprietà().isEmpty() && g.getMyStazioni().isEmpty() && g.getMyServizi().isEmpty())
				throw new NoProprietàException("\nNon hai proprietà da vendere!");
			System.out.println("Quale proprietà vuoi vendere?");
			List<CaselleProprietà> listaTot = new ArrayList<>(proprietàOrdinate);
			listaTot.addAll(g.getMyStazioni());
			listaTot.addAll(g.getMyServizi());
			List<String> scelteMieProprietà = listaTot.stream().map(CaselleProprietà::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TastieraSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CaselleProprietà pProposta = listaTot.get(n);

			int sRichiesti;
			System.out.println(String.format("Quanti soldi vuoi richiedere? (Il giocatore %s ha %d$)",
					gScambio.getNome(), gScambio.getPortafoglio()));
			sRichiesti = TastieraSingleton.prendiInput(1, Integer.MAX_VALUE);
			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, sRichiesti, pProposta,
					null, gimpl);

		} else if (mod == ModScambi.COMPRARE) {
			System.out.println("Quale proprietà vuoi comprare?");
			List<CaselleProprietà> listaTotScambio = new ArrayList<>(proprietàScambioOrdinate);
			listaTotScambio.addAll(gScambio.getMyStazioni());
			listaTotScambio.addAll(gScambio.getMyServizi());
			List<String> scelteProprietàScambio = listaTotScambio.stream().map(CaselleProprietà::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);
			n = TastieraSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CaselleProprietà pRichiesta = listaTotScambio.get(n);

			int sProposti;
			System.out.println(String.format("Quanti soldi offri? (hai %d$)", g.getPortafoglio()));
			sProposti = TastieraSingleton.prendiInput(1, g.getPortafoglio());
			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, sProposti, 0, null,
					pRichiesta, gimpl);

		} else if (mod == ModScambi.SCAMBIARE) {
			// NSCF
			System.out.println(String.format("Quale proprietà vuoi da %s ?", gScambio.getNome()));
			List<CaselleProprietà> gScambioListaTot = new ArrayList<>(proprietàScambioOrdinate);
			gScambioListaTot.addAll(gScambio.getMyStazioni());
			gScambioListaTot.addAll(gScambio.getMyServizi());
			List<String> scelteProprietàScambio = gScambioListaTot.stream().map(CaselleProprietà::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteProprietàScambio.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TastieraSingleton.inputMultiplo(scelteProprietàScambio);
			// Torna indietro
			if (n == scelteProprietàScambio.size() - 1) {
				return;
			}
			CaselleProprietà pRichiesta = gScambioListaTot.get(n);

			System.out.println("Quale proprietà offri?");
			List<CaselleProprietà> gListaTot = new ArrayList<>(proprietàOrdinate);
			gListaTot.addAll(g.getMyStazioni());
			gListaTot.addAll(g.getMyServizi());
			List<String> scelteMieProprietà = gListaTot.stream().map(CaselleProprietà::toString)
					.collect(Collectors.toList());
			// Aggiunge "INDIETRO"
			scelteMieProprietà.add(Colorato.BIANCO + "INDIETRO" + Colorato.RESET);

			n = TastieraSingleton.inputMultiplo(scelteMieProprietà);
			// Torna indietro
			if (n == scelteMieProprietà.size() - 1) {
				return;
			}
			CaselleProprietà pProposta = gListaTot.get(n);

			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, 0, pProposta, pRichiesta,
					gimpl);
		}
	}

	/**
	 * Questo metodo permette ad un giocatore umano di rispondere ad uno scambio che
	 * gli è stato proposto da un altro giocatore
	 */
	@Override
	public <T extends CaselleProprietà> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario,
			int sProposta, int sRichiesta, T pProposta, T pRichiesta, GiocoImpl gimpl) {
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
					GiocatoreImpl gi = new GiocatoreImpl();
					gi.risoluzioneScambio(mod, mittente, destinatario, 0, sRichiesta, pProposta, null, gimpl);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la sua proprietà?");
					int rilancio = TastieraSingleton.prendiInput(0, destinatario.getPortafoglio());
					GiocatoreImpl.getUmanoVirtualeImpl(mittente).rispostaScambio(ModScambi.COMPRARE, destinatario,
							mittente, rilancio, 0, null, pProposta, gimpl);
				}

			} else if (mod == ModScambi.COMPRARE) { // Cioè destinataio deve vendere

				if (modRisposta == ModRisposte.ACCETTO) {
					GiocatoreImpl gi = new GiocatoreImpl();
					gi.risoluzioneScambio(mod, mittente, destinatario, sProposta, 0, null, pRichiesta, gimpl);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println("A quanto rilanci la tua proprietà?");
					int rilancio = TastieraSingleton.prendiInput(0, mittente.getPortafoglio());
					GiocatoreImpl.getUmanoVirtualeImpl(mittente).rispostaScambio(ModScambi.VENDERE, destinatario,
							mittente, 0, rilancio, pRichiesta, null, gimpl);
				}

			} else if (mod == ModScambi.SCAMBIARE) {

				if (modRisposta == ModRisposte.ACCETTO) {
					GiocatoreImpl gi = new GiocatoreImpl();
					gi.risoluzioneScambio(mod, mittente, destinatario, 0, 0, pProposta, pRichiesta, gimpl);
				} else if (modRisposta == ModRisposte.RILANCIO) {
					System.out.println(String.format("Quale proprietà vuoi da %s in cambio di %s", mittente.getNome(),
							pRichiesta.getNome()));
					List<CaselleProprietà> listaTot = new ArrayList<>();
					listaTot.addAll(mittente.getMyProprietà());
					listaTot.addAll(mittente.getMyStazioni());
					listaTot.addAll(mittente.getMyServizi());
					n = TastieraSingleton.inputMultiplo(listaTot);
					CaselleProprietà pRilancio = listaTot.get(n);

					GiocatoreImpl.getUmanoVirtualeImpl(mittente).rispostaScambio(mod, destinatario, mittente, 0, 0,
							pRichiesta, pRilancio, gimpl);
				}

			}
		}

	}

}