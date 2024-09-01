package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CarteService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProbabilità;

public class ProbabilitàImpl implements CasellaService, CarteService{

	/**
	 * Variabile per la pescata casuale di una carta Probabilità
	 */
	private Random cartaPescata;
	
	public ProbabilitàImpl() {
		cartaPescata=new Random();
	}
	
	//Ottimizza con metodo static (?)
	/**
	 * Crea il mazzo delle carte Probabilità, assegnando a ogni carta
	 * (identificata con una stringa) un effetto da eseguire per
	 * il giocatore che l'ha pescata
	 */
	@Override
	public void creaMazzo(TabelloneImpl ti, Gioco partita) {

		GiocatoreImpl gi=new GiocatoreImpl();
		TabelloneSingleton tab=TabelloneSingleton.getIstanza();
		int i = 0;
		// GUADAGNA50
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Guadagni 50$. ");
			gi.incassa(g, 50);
		});
		// PAGA50
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Paga 50$ alla banca. ");
			gi.paga(g, 50, partita);
		});
		// GUADAGNA100
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Guadagni 100$. ");
			gi.incassa(g, 100);
		});
		// PAGA100
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Paga 100$ alla banca. ");
			gi.paga(g, 100, partita);
		});
		// VAIAP12
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			System.out.println("Vai a P12. ");
			int j = 0;
			while (!(tab.getCorrispondenza().get(j).getNome().equals("P12")))
				j++;
			g.setPosizione(j);
			ti.attivaCasella(g, ti, partita);
		});
		//VAIALLULTIMAPROPRIETà
		tab.getProbabilità().getMappaProbabilità().put(ListaProbabilità.values()[i++].name(), (Giocatore g) -> {
			String ultimaProprietà=tab.getListaProprietà().get(tab.getListaProprietà().size()-1).getNome();
			System.out.println("Vai a "+ultimaProprietà);
			int j=tab.getCorrispondenza().size()-1;
			while(!(tab.getCorrispondenza().get(j).getNome().equals(ultimaProprietà)))
				j--;
			g.setPosizione(j);
			ti.attivaCasella(g, ti, partita);
		});
		
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle carte Probabilità e
	 * la esegue
	 */
	@Override
	public void azioni(Giocatore g, TabelloneImpl ti, Gioco partita) {
		
		int n = cartaPescata.nextInt(TabelloneSingleton.getIstanza().getProbabilità().getMappaProbabilità().size());
		String probabilità = ListaProbabilità.values()[n].name();
		TabelloneSingleton.getIstanza().getProbabilità().getMappaProbabilità().get(probabilità).eseguiCarta(g);

	}

}
