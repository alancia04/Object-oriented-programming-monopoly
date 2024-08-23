package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

public class Stazioni extends CaselleProprietà {
	
	public Stazioni(String s, int pA, int pP) {
		super(s, pA, pP);
	}
	
	public String toString() {
		return " Nome: " + getNome() + " Prezzo: " + getPrezzoAcquisto() + (getAcquistabile() ? " Libero" : " Comprato");
	}

}
