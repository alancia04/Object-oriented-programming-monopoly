package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.Map;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProbabilità;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class ProbabilitàImpl implements CasellaService{

	/**
	 * Variabile per la pescata casuale di una carta Probabilità
	 */
	private UniformRandomProvider cartaPescata;
	
	/**
	 * Costruttore della classe
	 * Inizializza l'oggetto Random per pescare le carte
	 */
	public ProbabilitàImpl() {
		cartaPescata = RandomSource.WELL_1024_A.create();
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle Probabilità e la esegue
	 * 
	 * @param g Il giocatore che pesca la carta Probabilità
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, Gioco gioco) {
		
		TabelloneSingleton tab = gioco.getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		GiocatoreImpl gi=new GiocatoreImpl();
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su una Probabilità! La carta pescata è: ", g.getNome()));
		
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
			try {
				gi.paga(g, 50, false, gioco);
			} catch (SoldiInsufficientiException e) {}
			break;
		}
		case GUADAGNA100:{
			TastieraSingleton.aggiornaLog("\nGuadagni 100$. ");
			gi.incassa(g, 100);
			break;
		}
		case PAGA100:{
			TastieraSingleton.aggiornaLog("\nPaga 100$ alla banca. ");
			try {
				gi.paga(g, 100, false, gioco);
			} catch (SoldiInsufficientiException e) {}
			break;
		}
		case VAIAPROPRIETàRANDOM: {
			UniformRandomProvider random = RandomSource.WELL_1024_A.create();
			List<Proprietà> listaP = tab.getListaProprietà();
			int index = random.nextInt(listaP.size());
			
			Proprietà goal = listaP.get(index);
			TastieraSingleton.aggiornaLog(String.format("\nVai a %s", goal.getNome()));
		    // Ottengo la posizione sul tabellone della proprietà P12
		    for (Map.Entry<Integer, Casella> entry : tab.getCorrispondenza().entrySet()) {
		        if (entry.getValue().equals(goal)) {
		        	g.setPosizione(entry.getKey());
		        }
		    }
            ti.attivaCasella(g, gioco); // Attiva la casella sulla quale il giocatore si trova ora
            break;
		}
		case VAIALLULTIMAPROPRIETà:{
			Proprietà ultimaProprietà = tab.getListaProprietà().get(tab.getListaProprietà().size()-1);
			TastieraSingleton.aggiornaLog(String.format("\nVai a %s", ultimaProprietà.getNome()));
			int j=tab.getCorrispondenza().size()-1;
			while(!(tab.getCorrispondenza().get(j).getNome().equals(ultimaProprietà.getNome())))
				j--;
			
			// Imposta la posizone del giocatore sull'ultima proprietà
			g.setPosizione(j);
			ti.attivaCasella(g, gioco);
			break;
		}
		
		
		}
		
	}

}
