package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

public class Servizi extends CaselleProprietà {
	
	public Servizi(String s, int pA, int pP) {
		super(s,pA,pP);
	}

	@Override
	public String toString() {
		return " Nome: " + getNome() + " Prezzo: " + getPrezzoAcquisto() + (getAcquistabile() ? " Libero" : " Comprato");
	}


}
