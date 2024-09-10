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
	
	// Visualizza lo stato della partita
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("\nStato del gioco: ");
		for (Giocatore elem : giocatori) {
			sb.append("\n" + elem);
		    // Ordina le proprietà del giocatore per numero
	        List<Proprietà> proprietàOrdinate = new ArrayList<>(elem.getMyProprietà());
	        proprietàOrdinate.sort((p1, p2) -> Integer.compare(p1.getNumero(), p2.getNumero()));
	        
			sb.append("\n - Proprietà: ");
			for (Proprietà prop : proprietàOrdinate)
				sb.append(String.format("\n%s, case: %d, affitto: %d;", prop.getNomeColorato(), prop.getNumCase(), prop.getPrezzoPagamento())); 

			sb.append("\n - Stazioni: ");
			for (Stazioni prop : elem.getMyStazioni())
				sb.append(String.format("\n%s, ", prop.getNomeColorato()));
			sb.delete(sb.length()-2, sb.length()-1); // Elimina ", "

			sb.append("\n - Servizi: ");
			for (Servizi prop : elem.getMyServizi())
				sb.append(String.format("\n%s, ", prop.getNomeColorato()));
			sb.delete(sb.length()-2, sb.length()-1); // Elimina ", "
		}
		sb.append("\n");
		sb.append("\n" + tabellone);
		return sb.toString();
	}

}
