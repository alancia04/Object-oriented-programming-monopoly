package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Stazioni extends CaselleProprietà {
	
	public Stazioni(String s, int pA, int pP) {
		super(s, pA, pP);
	}
	
	public String toString() {
		return getNome() + " Prezzo: " + getPrezzoAcquisto() + (getAcquistabile() ? " Libero" : " Comprato");
	}

}
