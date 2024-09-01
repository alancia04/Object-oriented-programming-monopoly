package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.util.HashMap;

import it.univaq.disim.lpo.monopoliunivaq.core.service.EseguiCarta;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Imprevisti extends Carte {
	
	// NO ESEGUICARTA :(
	public HashMap<String, EseguiCarta> mappaImprevisti;

	public Imprevisti(String s) {
		super(s);
		mappaImprevisti = new HashMap<>();
	}
	
	public HashMap<String, EseguiCarta> getMappaImprevisti(){
		return mappaImprevisti;
	}
	
	public void setMappaImprevisti(HashMap<String, EseguiCarta> m) {
		mappaImprevisti=m;
	}

	@Override
	public String toString() {
		return " Imprevisti ";
	}	

}

