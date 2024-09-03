package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModRisposte;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;

public class UmanoImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * 
	 */
	@Override
	public void mosseTurno(Giocatore g, TabelloneImpl tab, GiocoImpl gimpl) {
		UmanoImpl uI = new UmanoImpl();
		boolean bool = true;
		while (bool) {
			System.out.println("Quale mossa vuoi fare? \n0 = costruire delle case \n1 = fare degli "
					+ "scambi \n2 = visualizzare stato di un giocatore \n3 = visualizza lo stato della partita "
					+ "\n4 = salva la partita \n5 = leggi il log della partita \n6 = passare il turno");
			int scelta = TastieraSingleton.prendiInput(0, 6);
			switch (scelta) {
			case 0: { // Costruisci case
				ProprietàImpl pi=new ProprietàImpl();
				try {
					pi.costruisciCasa(g, gimpl);
				} catch (NoProprietàException e) {
					System.out.println("Non hai proprietà");
				};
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
				int cont = 0;
				for (Giocatore gio : gimpl.getGioco().getGiocatori())
					System.out.println(cont++ + ": " + gio.getNome());
				int n = TastieraSingleton.prendiInput(0, cont);
				Giocatore view = gimpl.getGioco().getGiocatori().get(n);

				System.out.println(view);// Stampa tutto tramite toString
				uI.stampaProprietà(view);
				break;
			}
			case 3: { // Visualizza stato partita
				gimpl.statoGioco();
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
				bool = false;
			}
			}
		}
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare un altro giocatore, se non si dispone di
	 * alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException {
		GiocatoreImpl gI = new GiocatoreImpl();
		while (g.getPortafoglio() <= costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				throw new NoProprietàException();
			} else {
				int cont = 0;
				HashMap<Integer, CaselleProprietà> mappa = new HashMap<>();
				for (Proprietà p : g.getMyProprietà()) {
					System.out
							.println(cont + ": " + p.getNome() + " dalla quale ricevi " + (p.getPrezzoAcquisto() / 2));
					mappa.put(cont++, p);
				}
				int casoProp = cont;
				for (Servizi s : g.getMyServizi()) {
					System.out
							.println(cont + ": " + s.getNome() + " dalla quale ricevi " + (s.getPrezzoAcquisto() / 2));
					mappa.put(cont++, s);
				}
				int casoServ = cont;
				for (Stazioni s : g.getMyStazioni()) {
					System.out
							.println(cont + ": " + s.getNome() + " dalla quale ricevi " + (s.getPrezzoAcquisto() / 2));
					mappa.put(cont++, s);
				}
				System.out.println("Inserisci il numero associato alla proprietà che vuoi vendere");
				int n = TastieraSingleton.prendiInput(0, cont);
				if (n <= casoProp) { // vedere forse uno switch
					g.getMyProprietà().remove(mappa.get(n));
				} else if (n > casoProp && n <= casoServ) {
					g.getMyServizi().remove(mappa.get(n));
				} else {
					g.getMyStazioni().remove(mappa.get(n));
				}
				mappa.get(n).setAcquistabile(true);
				gI.incassa(g, mappa.get(n).getPrezzoAcquisto() / 2);
			}
		}
		gI.paga(g, costo, gimpl);
	}

	/**
	 * 
	 */
	@Override
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException {

		int cont = 0;
		System.out.println(g.getNome() + ", scegli con chi effettuare lo scambio");
		for (Giocatore p : gimpl.getGioco().getGiocatori())
			System.out.println(cont++ + ": " + p.getNome());
		int n = TastieraSingleton.prendiInput(0, cont);
		Giocatore gScambio = gimpl.getGioco().getGiocatori().get(n);

		System.out.println("Cosa vuoi fare?");
		cont = 0;
		for (ModScambi m : ModScambi.values())
			System.out.println(cont++ + ": " + m.toString());
		n = TastieraSingleton.prendiInput(0, 2);
		ModScambi mod = ModScambi.values()[n];

		// Eccezione se gScambio non ha proprietà e vuoi comprare o scambiare da lui
		if (mod != ModScambi.VENDERE && gScambio.getMyProprietà().isEmpty() && gScambio.getMyStazioni().isEmpty()
				&& gScambio.getMyServizi().isEmpty())
			throw new NoProprietàException("Il giocatore scelto non ha proprietà da vendere o scambiare");

		if (mod == ModScambi.VENDERE) {
			if(g.getMyProprietà().isEmpty() && g.getMyStazioni().isEmpty()
				&& g.getMyServizi().isEmpty())
				throw new NoProprietàException("Non ha proprietà da vendere");
			List<CaselleProprietà> listaTot = new ArrayList<>();
			listaTot.addAll(g.getMyProprietà());
			listaTot.addAll(g.getMyStazioni());
			listaTot.addAll(g.getMyServizi());

			System.out.println("Quale proprietà vuoi vendere?");
			cont = 0;
			for (CaselleProprietà p : listaTot)
				System.out.println(cont++ + ": " + p);
			n = TastieraSingleton.prendiInput(0, cont);
			CaselleProprietà pProposta = listaTot.get(n);

			System.out.println("Quanti soldi vuoi richiedere?");
			int sRichiesti = TastieraSingleton.prendiInput(0, gScambio.getPortafoglio());

			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, sRichiesti, pProposta,
					null, gimpl);
		} else if (mod == ModScambi.COMPRARE) {
			List<CaselleProprietà> listaTot = new ArrayList<>();
			listaTot.addAll(gScambio.getMyProprietà());
			listaTot.addAll(gScambio.getMyStazioni());
			listaTot.addAll(gScambio.getMyServizi());

			System.out.println("Quale proprietà vuoi comprare?");
			cont = 0;
			for (CaselleProprietà p : listaTot)
				System.out.println(cont++ + ": " + p);
			n = TastieraSingleton.prendiInput(0, cont);
			CaselleProprietà pRichiesta = listaTot.get(n);

			System.out.println("Quanti soldi offri?");
			int sProposti = TastieraSingleton.prendiInput(0, g.getPortafoglio());

			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, sProposti, 0, null,
					pRichiesta, gimpl);
		} else if (mod == ModScambi.SCAMBIARE) {
			List<CaselleProprietà> gListaTot = new ArrayList<>();
			gListaTot.addAll(g.getMyProprietà());
			gListaTot.addAll(g.getMyStazioni());
			gListaTot.addAll(g.getMyServizi());

			List<CaselleProprietà> gScambioListaTot = new ArrayList<>();
			gScambioListaTot.addAll(gScambio.getMyProprietà());
			gScambioListaTot.addAll(gScambio.getMyStazioni());
			gScambioListaTot.addAll(gScambio.getMyServizi());

			System.out.println("Quale proprietà vuoi da " + gScambio.getNome() + " ?");
			cont = 0;
			for (CaselleProprietà p : gScambioListaTot)
				System.out.println(cont++ + ": " + p);
			n = TastieraSingleton.prendiInput(0, cont);
			CaselleProprietà pRichiesta = gScambioListaTot.get(n);

			System.out.println("Quale proprietà offri?");
			cont = 0;
			for (CaselleProprietà p : gListaTot)
				System.out.println(cont++ + ": " + p);
			n = TastieraSingleton.prendiInput(0, cont);
			CaselleProprietà pProposta = gListaTot.get(n);

			GiocatoreImpl.getUmanoVirtualeImpl(gScambio).rispostaScambio(mod, g, gScambio, 0, 0, pProposta, pRichiesta,
					gimpl);
		}

	}

	/**
	 * 
	 */
	@Override
	public void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl) {
		// mittente è il giocatore che lancia la proposta,
		// destinatario è quello che la riceve e che ora deve rispondere

		TastieraSingleton.aggiornaLog("\n~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~\n" + "\nMittente: "
				+ mittente.getNome() + "\nDestinatario: " + destinatario.getNome() + "\nProposta: "
				+ ((sProposta == 0) ? pProposta.getNome() : sProposta + "$") + "\nRichiesta: "
				+ ((sRichiesta == 0) ? pRichiesta.getNome() : sRichiesta + "$"));

		System.out.println("\n" + destinatario.getNome() + ", cosa vuoi fare?");
		int cont = 0;
		for (ModRisposte m : ModRisposte.values())
			System.out.println(cont++ + ": " + m.toString());
		int n = TastieraSingleton.prendiInput(0, 2);
		ModRisposte modRisposta = ModRisposte.values()[n];

		if (modRisposta == ModRisposte.RIFIUTO) {
			TastieraSingleton.aggiornaLog(destinatario.getNome() + " ha rifiutato lo scambio!");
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
					System.out.println(
							"Quale proprietà vuoi da " + mittente.getNome() + " in cambio di " + pRichiesta.getNome());
					List<CaselleProprietà> listaTot = new ArrayList<>();
					listaTot.addAll(mittente.getMyProprietà());
					listaTot.addAll(mittente.getMyStazioni());
					listaTot.addAll(mittente.getMyServizi());

					cont = 0;
					for (CaselleProprietà p : listaTot)
						System.out.println(cont++ + ": " + p);
					n = TastieraSingleton.prendiInput(0, cont);
					CaselleProprietà pRilancio = listaTot.get(n);
					GiocatoreImpl.getUmanoVirtualeImpl(mittente).rispostaScambio(mod, destinatario, mittente, 0, 0,
							pRilancio, pProposta, gimpl);
				}

			}
		}

	}

}