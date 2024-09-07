package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaImprevisti;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;

public class ImprevistiImpl implements CasellaService {

	/**
	 * Variabile per la pescata casuale di una carta Imprevisto
	 */
	private Random cartaPescata;

	public ImprevistiImpl() {
		cartaPescata = new Random();
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle carte Imprevisto e la esegue
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {

		TabelloneSingleton tab = gimpl.getGioco().getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		TastieraSingleton.aggiornaLog(String.format(" ed è finito su un Imprevisto! La carta pescata è: ", g.getNome()));
		int n = cartaPescata.nextInt(ListaImprevisti.values().length);
		ListaImprevisti imprevisto = ListaImprevisti.values()[n];
		
		switch(imprevisto) {
		
		case VAIINPRIGIONE:{
			TastieraSingleton.aggiornaLog("\nAvanza fino alla Prigione più vicina. ");
			while (!(tab.getCorrispondenza().get(g.getPosizione()).getNome().equals(tab.getPrigioni().getNome())))
				g.setPosizione((g.getPosizione() + 1) % tab.getCorrispondenza().size());
			ti.attivaCasella(g, gimpl);
			break;
		}
		case AVANTI3:{
			TastieraSingleton.aggiornaLog("\nVai avanti di 3 caselle. ");
			g.setPosizione(g.getPosizione() + 3);
			ti.attivaCasella(g, gimpl);
			break;
		}
		case DIETRO3:{
			TastieraSingleton.aggiornaLog("\nVai indietro di 3 caselle. ");
			g.setPosizione(g.getPosizione() - 3);
			ti.attivaCasella(g, gimpl);
			break;
		}
		case VAIALVIA:{
			TastieraSingleton.aggiornaLog("\nVai al via. ");
			g.setPosizione(0);
	        // Il metodo di controllo del Via viene richiamato a prescindere
	        // nel metodo di Giocatore, se necessario
	        ti.attivaCasella(g, gimpl); // Attiva la casella "Via"
	        break;
		}
		case PAGAPEROGNICASA:{
			TastieraSingleton.aggiornaLog("\nPaga 20$ per ogni casa in tuo possesso. ");
			n = 0;
			for (Proprietà p : g.getMyProprietà())
				n += p.getNumCase();
			GiocatoreImpl gi= new GiocatoreImpl();
			gi.paga(g, n * 20, gimpl);
			break;
		}
		case COMPRAPROPRIETàLIBERA:{
			TastieraSingleton.aggiornaLog("\nCompra una delle Proprietà acquistabili; se non ce ne sono, guadagni 100$ ");
			GiocatoreImpl gi= new GiocatoreImpl();
			try {
				List<Proprietà> propLibere = new ArrayList<>();
				for (Proprietà p : tab.getListaProprietà())
					if (p.getAcquistabile())
						propLibere.add(p);
				if (propLibere.size() == 0)
					// NULL
					throw new NoProprietàException("\nNon ci sono proprietà libere, quindi incassi 100$");

				n = TastieraSingleton.inputMultiplo(propLibere);
				gi.conseguenzaAcquistoProprietà(g, propLibere.get(n), gimpl);
			} catch (NoProprietàException e) {
				TastieraSingleton.aggiornaLog(e.getMessage());
				gi.incassa(g, 100);
			}
			break;
		}
		
		}
		
	}

}
