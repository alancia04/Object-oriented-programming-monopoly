package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Random;
import java.util.stream.Stream;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProbabilità;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

public class ProbabilitàImpl implements CasellaService{

	/**
	 * Variabile per la pescata casuale di una carta Probabilità
	 */
	private Random cartaPescata;
	
	public ProbabilitàImpl() {
		cartaPescata=new Random();
	}

	/**
	 * Pesca casualmente una carta dal mazzo delle carte Probabilità e
	 * la esegue
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		
		TabelloneSingleton tab = gimpl.getGioco().getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		GiocatoreImpl gi=new GiocatoreImpl();
		TastieraSingleton.aggiornaLog(String.format(" %s è finito su una Probabilità! La carta pescata è: ", g.getNome()));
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
			// Il giocatore va alla proprietà P12
            TastieraSingleton.aggiornaLog("\nVai a P12. ");
            // Trova l'indice della proprietà P12 nel tabellone
            int p12Index = -1;
            for (int i = 0; i < tab.getCorrispondenza().size(); i++) {
                if (ListaProprietà.P12.name().equals(tab.getCorrispondenza().get(i).getNome())) {
                    p12Index = i;
                    break;
                }
            }
            // Sposta il giocatore alla posizione trovata e attiva la casella
            if (p12Index != -1) {
                g.setPosizione(p12Index);
                ti.attivaCasella(g, gimpl);
            } else {
            	// Registra un errore se P12 non è trovato
                TastieraSingleton.aggiornaLog("\nErrore: P12 non trovato nel tabellone.");
            }
            break;
        }
		case VAIALLULTIMAPROPRIETà:{
			String ultimaProprietà=tab.getListaProprietà().get(tab.getListaProprietà().size()-1).getNome();
			TastieraSingleton.aggiornaLog(String.format("\nVai a %s", ultimaProprietà));
			int j=tab.getCorrispondenza().size()-1;
			while(!(tab.getCorrispondenza().get(j).getNome().equals(ultimaProprietà)))
				j--;
			g.setPosizione(j);
			ti.attivaCasella(g, gimpl);
		}
		
		
		}
		
	}

}
