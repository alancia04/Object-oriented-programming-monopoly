package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.util.ArrayList;
import java.util.List;

public class Gioco {
	
	private TabelloneSingleton tabellone;
	private List<Giocatore> giocatori;

	public Gioco() {
		tabellone = TabelloneSingleton.getIstanza();
		giocatori = new ArrayList<>();
	}
	
	public TabelloneSingleton getTabellone() {
		return tabellone;
	}
	
	public List<Giocatore> getGiocatori(){
		return giocatori;
	}
	
	public void setGiocatori(List<Giocatore> l) {
		giocatori=l;
	}

}
