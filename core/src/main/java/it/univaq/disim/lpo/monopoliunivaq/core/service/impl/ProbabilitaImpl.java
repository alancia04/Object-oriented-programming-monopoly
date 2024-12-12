package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.Map;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaProbabilita;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Probabilita;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class ProbabilitaImpl implements CasellaService<Probabilita>{

	/**
	 * Variabile per la pescata casuale di una carta Probabilità
	 */
	private UniformRandomProvider cartaPescata;
	
	/**
	 * Costruttore della classe
	 * Inizializza l'oggetto Random per pescare le carte
	 */
	public ProbabilitaImpl() {
		cartaPescata = RandomSource.WELL_1024_A.create();
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle Probabilità e la esegue
	 * 
	 * @param g Il giocatore che pesca la carta Probabilità
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Probabilita pro, Giocatore g, Gioco gioco) {
		
		TabelloneSingleton tab = gioco.getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su una Probabilità! La carta pescata è: ", g.getNome()));
		
		// Pesca una carta probabilità casuale
		int n = cartaPescata.nextInt(ListaProbabilita.values().length);
		ListaProbabilita probabilità = ListaProbabilita.values()[n];
		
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
		    List<Proprieta> listaP = tab.getListaProprieta(); 
		    int index = random.nextInt(listaP.size());
		    
		    Proprieta goal = listaP.get(index);
		    TastieraSingleton.aggiornaLog(String.format("\nVai a %s", goal.getNome()));

		    // Ottieni la posizione sul tabellone della proprietà selezionata
		    for (Map.Entry<Integer, Casella> entry : tab.getCorrispondenza().entrySet()) {
		        if (entry.getValue().equals(goal)) {
		            g.setPosizione(entry.getKey());
		        }
		    }
		    ti.attivaCasella(g, gioco); // Attiva la casella sulla quale il giocatore si trova ora
		    break;
		}
		case VAIALLULTIMAPROPRIETà:{
			Proprieta ultimaProprietà = tab.getListaProprieta().get(tab.getListaProprieta().size()-1);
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
