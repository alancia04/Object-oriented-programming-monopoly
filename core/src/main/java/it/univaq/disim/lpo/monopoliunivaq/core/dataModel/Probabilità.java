package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.util.HashMap;

import it.univaq.disim.lpo.monopoliunivaq.core.service.EseguiCarta;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Probabilità extends Carte {
	
	// NO ESEGUICARTA :(
	public HashMap<String, EseguiCarta> mappaProbabilità;

	public Probabilità(String s) {
		super(s);
		mappaProbabilità = new HashMap<>();
	}
	
	public HashMap<String, EseguiCarta> getMappaProbabilità(){
		return mappaProbabilità;
	}
	
	public void setMappaProbabilità(HashMap<String, EseguiCarta> m) {
		mappaProbabilità=m;
	}

	@Override
	public String toString() {
		return " Probabilità ";
	}	

}
