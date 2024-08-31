package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Proprietà extends CaselleProprietà {
	
	private int numCase;
	private int prezzoCase;

	public Proprietà(String s, int pA, int pP, int pC) {
		super(s, pA, pP);
		numCase=0;
		prezzoCase = pC;
	}
	
	public int getNumCase() {
		return numCase;
	}
	
	public void setNumCase(int n) {
		numCase=n;
	}
	
	public int getPrezzoCase() {
		return prezzoCase;
	}

	@Override
	public String toString() {
		return getNome() + " Prezzo: " + getPrezzoAcquisto() + " Paga: " + getPrezzoPagamento()
		+ (getAcquistabile() ? " Libero" : " Comprato") + " Prezzo casa:" + prezzoCase;

	}

}
