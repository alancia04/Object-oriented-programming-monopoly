package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Gioco implements Serializable{
	
	private TabelloneSingleton tabellone;
	private List<Giocatore> giocatori;
	private Giocatore gTurno;
	private File log;

	public Gioco() {
		tabellone = TabelloneSingleton.getIstanza();
		giocatori = new ArrayList<>();
		gTurno=null;
		log=new File("log.txt");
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
	
	public Giocatore getGTurno(){
		return gTurno;
	}
	
	public void setGTurno(Giocatore g) {
		gTurno=g;
	}
	
	public File getLog(){
		return log;
	}


}
