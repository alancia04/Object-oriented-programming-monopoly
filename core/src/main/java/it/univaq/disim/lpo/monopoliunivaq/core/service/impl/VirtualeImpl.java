package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;

public class VirtualeImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * Questo metodo permette ad un giocatore virtuale di decidere cosa fare dopo aver 
	 * lanciato i dadi
	 */
	@Override
	public void mosseTurno(Giocatore g,TabelloneImpl tab, GiocoImpl gimpl) {
		List <Proprietà> terzine = new ArrayList<>();
		for (Proprietà p : g.getMyProprietà()) {
			ProprietàImpl pI = new ProprietàImpl();
			if (pI.controllaGruppo(g, p)) {
				terzine.add(p);
			}
		}
		
		if (terzine.isEmpty()) {
			// passi il turno o fai lo scambio (fai lo scambio se qualcuno ha una proprietà 
			// del tuo stesso colore)
			
		} else if (g.getPortafoglio() <= 200) {
			gimpl.passaggioTurno(g);		// passi il turno perchè hai la tezina ma hai pochi
											// soldi
			
		} else {
			//costruisci le case facendo sciegliere al computer in modo randomico su quale terzina
			// e quale proprietà
			
		}
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si hanno abbastanza soldi 
	 * per pagare, se non si dispone di alcuna proprietà si va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) {
		GiocatoreImpl gI = new GiocatoreImpl();
		while (g.getPortafoglio() <= costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				gI.bancarotta(gimpl, g); 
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
				if (n <= casoProp) {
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
		gI.paga(g, costo, gimpl);
	}

	/**
	 * Questo metodo permette ad un giocatore virtuale di proporre uno scambio ad 
	 * un altro giocatore
	 */
	@Override
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) {
		
	}

	/**
	 * Questo metodo permette ad un giocatore umano di rispondere ad uno scambio che gli è stato 
	 * proposto da un altro giocatore
	 */
	@Override
	public void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl) {
		
	}

}
