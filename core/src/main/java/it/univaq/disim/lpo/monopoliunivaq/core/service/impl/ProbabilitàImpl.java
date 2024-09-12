package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProbabilità;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

public class ProbabilitàImpl implements CasellaService{

	/**
	 * Variabile per la pescata casuale di una carta Probabilità
	 */
	private Random cartaPescata;
	
	/**
	 * Costruttore della classe
	 * Inizializza l'oggetto Random per pescare le carte
	 */
	public ProbabilitàImpl() {
		cartaPescata=new Random();
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle Probabilità e la esegue
	 * 
	 * @param g Il giocatore che pesca la carta Probabilità
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		
		TabelloneSingleton tab = gimpl.getGioco().getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		GiocatoreImpl gi=new GiocatoreImpl();
		TastieraSingleton.aggiornaLog(" ed è finito su una Probabilità! La carta pescata è: ");
		
		// Pesca una carta probabilità casuale
		int n = cartaPescata.nextInt(ListaProbabilità.values().length);
		ListaProbabilità probabilità = ListaProbabilità.values()[n];
		
		switch(probabilità) {
		
		case GUADAGNA50:{
			TastieraSingleton.aggiornaLog("\nGuadagni 50$. ");
			gi.incassa(g, 50);
			break;
		}
		case PAGA50:{
			TastieraSingleton.aggiornaLog("\nPaga 50$ alla banca. ");
			gi.paga(g, 50, gimpl);
			break;
		}
		case GUADAGNA100:{
			TastieraSingleton.aggiornaLog("\nGuadagni 100$. ");
			gi.incassa(g, 100);
			break;
		}
		case PAGA100:{
			TastieraSingleton.aggiornaLog("\nPaga 100$ alla banca. ");
			gi.paga(g, 100, gimpl);
			break;
		}
		case VAIAP12: {
		    TastieraSingleton.aggiornaLog("\nVai a P12. ");
		    Proprietà goal = tab.getListaProprietà().stream().filter(p -> p.getNome().equals(ListaProprietà.P12.name())).collect(Collectors.toList()).get(0);
		    // Ottiene la posizione della proprietà sul tabellone
		    for (Map.Entry<Integer, Casella> entry : tab.getCorrispondenza().entrySet()) {
		        if (entry.getValue().equals(goal)) {
		        	g.setPosizione(entry.getKey());
		        }
		    }
            ti.attivaCasella(g, gimpl); // Attiva la casella sulla quale il giocatore si trova
            break;
		}
		case VAIALLULTIMAPROPRIETà:{
			Proprietà ultimaProprietà = tab.getListaProprietà().get(tab.getListaProprietà().size()-1);
			TastieraSingleton.aggiornaLog(String.format("\nVai a %s", ultimaProprietà.getNomeColorato()));
			int j=tab.getCorrispondenza().size()-1;
			while(!(tab.getCorrispondenza().get(j).getNome().equals(ultimaProprietà.getNome())))
				j--;
			
			// Imposta la posizone del giocatore sull'ultima proprietà
			g.setPosizione(j);
			ti.attivaCasella(g, gimpl);
			break;
		}
		
		
		}
		
	}

}
