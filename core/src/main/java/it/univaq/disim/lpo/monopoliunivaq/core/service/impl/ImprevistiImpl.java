package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaImprevisti;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class ImprevistiImpl implements CasellaService {

	/**
	 * Variabile per la pescata casuale di una carta Imprevisto
	 */
	private UniformRandomProvider cartaPescata;
	
	/**
	 * Costruttore della classe
	 * Inizializza l'oggetto Random per pescare le carte
	 */
	public ImprevistiImpl() {
		cartaPescata = RandomSource.WELL_1024_A.create();
		//cartaPescata = new Random();
	}

	/**
	 * Pesca una carta casuale dal mazzo degli Imprevisto e la esegue
	 * 
	 * @param g Il giocatore che pesca la carta Imprevisto
	 * @param gimpl L'istanza di {@linkGiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {

		TabelloneSingleton tab = gimpl.getGioco().getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su un Imprevisto! La carta pescata è: ", g.getNome()));
		
		// Pesca una carta imprevisto casuale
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
			// Verifica se ha superato il Via
			tab.getVia().setPosizionePartenza(g.getPosizione());
			g.setPosizione((g.getPosizione() + 3) % tab.getCorrispondenza().size());
			tab.getVia().setPosizioneArrivo(g.getPosizione());
			ViaImpl vi = new ViaImpl();
			vi.azioni(g, gimpl);
			
			ti.attivaCasella(g, gimpl);
			break;
		}
		case DIETRO3:{
			TastieraSingleton.aggiornaLog("\nVai indietro di 3 caselle. ");
			g.setPosizione((g.getPosizione() - 3));
			// Se n<0, n%x sarà sempre n, quindi non serve mettere % sopra
			if(g.getPosizione() < 0)
				g.setPosizione(gimpl.getGioco().getTabellone().getCorrispondenza().size() + (g.getPosizione() + 1));
			ti.attivaCasella(g, gimpl);
			break;
		}
		case VAIALVIA:{
			TastieraSingleton.aggiornaLog("\nVai al via. ");
			g.setPosizione(0);
			
			tab.getVia().setPosizioneArrivo(0);
			ti.attivaCasella(g, gimpl);
	        break;
		}
		case PAGAPEROGNICASA:{
			TastieraSingleton.aggiornaLog("\nPaga 40$ per ogni casa in tuo possesso. ");
			n = 0;
			for (Proprietà p : g.getMyProprietà())
				n += p.getNumCase();
			GiocatoreImpl gi= new GiocatoreImpl();
			try {
				gi.paga(g, n * 40, gimpl, false);
			} catch (SoldiInsufficientiException e) {}
			break;
		}
		case COMPRAPROPRIETàLIBERA:{ // Non si può rifiutare di comprare
			TastieraSingleton.aggiornaLog("\nCompra una delle Proprietà acquistabili; se non ce ne sono, guadagni 100$ ");
			GiocatoreImpl gi= new GiocatoreImpl();
			try {
				List<Proprietà> propLibere = tab.getListaProprietà().stream()
                        .filter(Proprietà::getAcquistabile)
                        .collect(Collectors.toList());
				if (propLibere.size() == 0)
					throw new NoProprietàException("\nNon ci sono proprietà libere, quindi incassi 100$");
				
				// Gestione per giocatore umano
				if(!g.getIsVirtuale()) {
					n = TastieraSingleton.inputMultiplo(propLibere);
					gi.conseguenzaAcquistoProprietà(g, propLibere.get(n), gimpl);
				}
				else {
					// Gestione per giocatore virtuale
					ProprietàImpl pi = new ProprietàImpl();
					for (int i = 0; i < g.getMyProprietà().size() - 1; i++) {
						// Se ha 2 proprietà dello stesso colore (su cui non ha già una terzina),
						// ricerca una proprietà dello stesso colore
						if (g.getMyProprietà().get(i).getColor().equals(g.getMyProprietà().get(i + 1).getColor()) && !pi.controllaGruppo(g, g.getMyProprietà().get(i))) {
							Color colore = g.getMyProprietà().get(i).getColor();
							List<Proprietà> proprietàCercata = propLibere.stream().filter(p -> p.getColor().equals(colore)).collect(Collectors.toList());
							if(proprietàCercata.size() != 0 && g.getPortafoglio() >= proprietàCercata.get(0).getPrezzoAcquisto()) {
								gi.conseguenzaAcquistoProprietà(g, proprietàCercata.get(0), gimpl);
								return;
							}
						}
					}
					// Se non ha preferenze, ne prende una qualsiasi
					UniformRandomProvider casuale = RandomSource.WELL_1024_A.create();
					//Random casuale = new Random();
					n = casuale.nextInt(propLibere.size());
					gi.conseguenzaAcquistoProprietà(g, propLibere.get(0), gimpl);
				}
			} catch (NoProprietàException e) {
				TastieraSingleton.aggiornaLog(e.getMessage());
				gi.incassa(g, 100);
			}
			break;
		}
		
		}
		
	}

}
