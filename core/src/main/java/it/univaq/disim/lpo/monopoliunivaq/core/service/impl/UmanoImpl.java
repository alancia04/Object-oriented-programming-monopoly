package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.HashMap;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class UmanoImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * 
	 */
	@Override
	public void mosseTurno(Giocatore g, TabelloneImpl tab, Gioco partita) {
		boolean bool = true;
		while (bool) {
			System.out.println("Quale mossa vuoi fare: 0 = costruire delle case, 1 = fare degli "
				+ "scambi, 2 = vedere il portafoglio, 3 = vedere la lista di proprietà , 4 = passare il turno");
			int scelta = TastieraSingleton.prendiInput(0, 5);
			switch (scelta) {
				case 0: {
					UmanoImpl uI = new UmanoImpl();
					uI.costruisciCase(g, partita);
					break;
				}
				case 1: {
					UmanoImpl uI = new UmanoImpl();
					uI.propostaScambio(g, partita);
					break;
				}
				case 2: {
					System.out.println("Hai un portafoglio di " + g.getPortafoglio() + " soldi");
					break;
				}
				case 3: {
					GiocatoreImpl gI = new GiocatoreImpl();
					gI.stampaProprietà(g, partita);
					break;
				}
				case 4: {
					bool = false;
				}
			}
		}
	}
	
	/**
	 * 
	 */
	@Override
	public void costruisciCase (Giocatore g, Gioco partita) {
		
	}
	
	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si hanno abbastanza soldi 
	 * per pagare un altro giocatore, se non si dispone di alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, Gioco partita) {
		GiocatoreImpl gI = new GiocatoreImpl();
		while (g.getPortafoglio() <= costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				gI.bancarotta(partita, g);
			} else {
				int cont = 0;
				HashMap<Integer, CaselleProprietà> mappa = new HashMap<>();
				for (Proprietà p : g.getMyProprietà()) {
					System.out.println(cont + ": " + p.getNome() + " dalla quale ricevi " + (p.getPrezzoAcquisto() / 2));
					mappa.put(cont++, p);
				}
				int casoProp = cont;
				for (Servizi s : g.getMyServizi()) {
					System.out.println(cont + ": " + s.getNome() + " dalla quale ricevi " + (s.getPrezzoAcquisto() / 2));
					mappa.put(cont++, s);
				}
				int casoServ = cont;
				for (Stazioni s : g.getMyStazioni()) {
					System.out.println(cont + ": " + s.getNome() + " dalla quale ricevi " + (s.getPrezzoAcquisto() / 2));
					mappa.put(cont++, s);
				}
				System.out.println("Inserisci il numero associato alla proprietà che vuoi vendere");
				int n = TastieraSingleton.prendiInput(0, cont);
				if (n <= casoProp) {							//vedere forse uno switch
					g.getMyProprietà().remove(mappa.get(n));
				} else if (n > casoProp && n <= casoServ) {
					g.getMyServizi().remove(mappa.get(n));
				} else {
					g.getMyStazioni().remove(mappa.get(n));
				}
				mappa.get(n).setAcquistabile(true);
				gI.incassa(g, mappa.get(n).getPrezzoAcquisto()/2);
			}
		}
		gI.paga(g, costo, partita);
	}

	/**
	 * 
	 */
	@Override
	public void propostaScambio(Giocatore g, Gioco partita) {
		int cont = 0;
		System.out.println("Il giocatore di turno può scegliere con chi effettuare lo scambio");
		for (Giocatore p : partita.getGiocatori()) {
			System.out.println(cont++ + ": " + p.getNome());
		}
		int n = TastieraSingleton.prendiInput(0, cont);
		Giocatore gScambio = partita.getGiocatori().get(n);
		System.out.println("Vuoi ricevere da " + gScambio.getNome() + " 0: soldi o 1: proprietà");
		n = TastieraSingleton.prendiInput(0, 1);
		if (n == 0) {
			cont = 0;
			for (Proprietà p : g.getMyProprietà()) {
				System.out.println(cont++ + ": " + p.getNome());
			}
			int casoProp = cont;
			for (Servizi s : g.getMyServizi()) {
				System.out.println(cont++ + ": " + s.getNome());
			}
			int casoServ = cont;
			for (Stazioni s : g.getMyStazioni()) {
				System.out.println(cont++ + ": " + s.getNome());
			}
			System.out.println("Quale proprietà vuoi cedere?");
			n = TastieraSingleton.prendiInput(0, cont);
			System.out.println("Quanti soldi vuoi richiedere?");
			int soldi = TastieraSingleton.prendiInput(0, gScambio.getPortafoglio());
			CaselleProprietà propDiScambio;
			if (n <= casoProp) {
				propDiScambio = g.getMyProprietà().get(n);
			} else if (n > casoProp && n <= casoServ) {
				propDiScambio = g.getMyServizi().get(n-casoProp);
			} else {
				propDiScambio = g.getMyStazioni().get(n-casoServ);
			}
			if (gScambio.getIsVirtuale()) {
				VirtualeImpl vI = new VirtualeImpl();
				vI.rispostaScambio(g, gScambio, soldi, propDiScambio);
			} else {
				UmanoImpl uI = new UmanoImpl();
				uI.rispostaScambio(g, gScambio, soldi, propDiScambio);
			}
		} else {
			
		}
	}

	/**
	 * 
	 */
	@Override
	public void rispostaScambio(Giocatore mittente, Giocatore destinatario, int soldi, CaselleProprietà propDiScambio) {
		System.out.println(destinatario.getNome() + " accetti lo scambio proposta da " + mittente.getNome() + 
		" tra la proprietà " + propDiScambio.getNome() + " in cambio di " + soldi + " soldi? \n" +
		"0: accetti, 1: rifiuti, 2:controfferta");
		int n = TastieraSingleton.prendiInput(0, 2);
		switch (n) {
		case 0: {
			GiocatoreImpl gI = new GiocatoreImpl();
			gI.risoluzioneScambio(mittente, destinatario, soldi, propDiScambio);
		}
		case 1: {
			return;
		}
		case 2:{
			System.out.println("Quanti soldi vuoi dare per la proprietà " + propDiScambio.getNome() + " ?");
			soldi = TastieraSingleton.prendiInput(0, destinatario.getPortafoglio());
			UmanoImpl uI = new UmanoImpl();
			uI.rispostaScambio(mittente, destinatario, soldi, propDiScambio);
			break;
		}
		}
	}

}