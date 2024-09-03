package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CarteService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaImprevisti;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;

public class ImprevistiImpl implements CasellaService, CarteService{

	/**
	 * Variabile per la pescata casuale di una carta Imprevisto
	 */
	private Random cartaPescata;
	
	public ImprevistiImpl() {
		cartaPescata=new Random();
	}
	
	//Ottimizza con metodo static (?)
	/**
	 * Crea il mazzo delle carte Imprevisto, assegnando a ogni carta
	 * (identificata con una stringa) un effetto da eseguire per
	 * il giocatore che l'ha pescata
	 */
	@Override
	public void creaMazzo(TabelloneImpl ti, GiocoImpl gimpl) {
		
		GiocatoreImpl gi=new GiocatoreImpl();
		TabelloneSingleton tab=TabelloneSingleton.getIstanza();
		int i = 0;
		//VAIINPRIGIONE
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Avanza fino alla Prigione più vicina. ");
			while (!(tab.getCorrispondenza().get(g.getPosizione()).getNome().equals(tab.getPrigioni().getNome())))
				g.setPosizione((g.getPosizione() + 1) % tab.getCorrispondenza().size());
			ti.attivaCasella(g, ti, gimpl);
		});
		//AVANTI3
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Vai avanti di 3 caselle. ");
			g.setPosizione(g.getPosizione() + 3);	//Metodo movimento?
			ti.attivaCasella(g, ti, gimpl);
		});
		//DIETRO3
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Vai indietro di 3 caselle. ");
			g.setPosizione(g.getPosizione() - 3);
			ti.attivaCasella(g, ti, gimpl);
		});
		//VAIALVIA
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Vai al via. ");
			g.setPosizione(0);
			// Il metodo di controllo del Via viene richiamato a prescindere
			// nel metodo di Giocatore
		});
		//PAGAPEROGNICASA
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Paga 20$ per ogni casa in tuo possesso. ");
			int n=0;
			for(Proprietà p:g.getMyProprietà())
				n+=p.getNumCase();
			gi.paga(g, n*20, gimpl);
		});
		//COMPRAPROPRIETàLIBERA
		tab.getImprevisti().getMappaImprevisti().put(ListaImprevisti.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Compra una delle Proprietà acquistabili; se non ce ne sono, guadagni 100$ ");
			try {
				List<Proprietà> propLibere=new ArrayList<>();
				for(Proprietà p:tab.getListaProprietà())
					if(p.getAcquistabile())
						propLibere.add(p);
				if(propLibere.size()==0)
					// NULL 
					throw new NoProprietàException(null); 
				
				for(int j=0;j<propLibere.size();j++)
					System.out.println(j+": "+propLibere.get(j).getNome()+", prezzo: "+propLibere.get(j).getPrezzoAcquisto());
				int n=TastieraSingleton.prendiInput(0, propLibere.size()-1);
				gi.conseguenzaAcquistoProprietà(g, propLibere.get(n), gimpl);
			}catch(NoProprietàException e) {
				gi.incassa(g, 100);
			}
		});
		
		
		
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle carte Imprevisto e
	 * la esegue
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, GiocoImpl gimpl) {
		
		int n=cartaPescata.nextInt(TabelloneSingleton.getIstanza().getImprevisti().getMappaImprevisti().size());
		String imprevisto=ListaImprevisti.values()[n].name();
		TabelloneSingleton.getIstanza().getImprevisti().getMappaImprevisti().get(imprevisto).eseguiCarta(g);

	}

}
