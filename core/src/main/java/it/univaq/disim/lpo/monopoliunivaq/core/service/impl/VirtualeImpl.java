package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.HashMap;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class VirtualeImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * 
	 */
	@Override
	public void mosseTurno(Giocatore g,TabelloneImpl tab, Gioco partita) {
		boolean bool = true;
		while (bool) {
			Random random = new Random();
			int scelta = random.nextInt(5);
			switch (scelta) {
				case 0: {
					// scambi
					break;
				}
				case 1: {
					// costruire case
					break;
				}
				case 2: {
					// vedere il portafoglio		(forse eliminerei dato che è il computer)
					break;
				}
				case 3: {
					// vedere la lista di proprietà	(forse eliminerei dato che è il computer)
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
	 * per pagare, se non si dispone di alcuna proprietà si va in bancarotta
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
					mappa.put(cont++, p);
				}
				int casoProp = cont;
				for (Servizi s : g.getMyServizi()) {
					mappa.put(cont++, s);
				}
				int casoServ = cont;
				for (Stazioni s : g.getMyStazioni()) {
					mappa.put(cont++, s);
				}
				Random random = new Random();
				int n = random.nextInt(cont+1);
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
		
	}

	/**
	 * 
	 */
	@Override
	public void rispostaScambio(Giocatore mittente, Giocatore destinatario, int soldi, CaselleProprietà propDiScambio) {
		
	}

}
