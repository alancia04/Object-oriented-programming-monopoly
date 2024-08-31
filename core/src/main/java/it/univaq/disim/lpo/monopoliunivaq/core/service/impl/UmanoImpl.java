package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.HashMap;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class UmanoImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * 
	 */
	@Override
	public void mosseTurno(Giocatore g, TabelloneImpl tab) {
		
	}
	
	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si hanno abbastanza soldi 
	 * per pagare un altro giocatore, se non si dispone di alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo) {
		GiocatoreImpl gI = new GiocatoreImpl();
		while (g.getPortafoglio() <= costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				gI.bancarotta(); // vedere parametro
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
		gI.paga(g, costo);
	}

	/**
	 * 
	 */
	@Override
	public void propostaScambio(Giocatore g) {

	}

	/**
	 * 
	 */
	@Override
	public void rispostaScambio(Giocatore g) {

	}

}