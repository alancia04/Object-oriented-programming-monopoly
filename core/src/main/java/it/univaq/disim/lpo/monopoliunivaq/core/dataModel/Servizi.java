package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Servizi extends CaselleProprietà {
	
	public Servizi(String s, int pA, int pP) {
		super(s,pA,pP);
	}

	@Override
	public String toString() {
		return getNome() + " Prezzo: " + getPrezzoAcquisto() + (getAcquistabile() ? " Libero" : " Comprato");
	}


}
