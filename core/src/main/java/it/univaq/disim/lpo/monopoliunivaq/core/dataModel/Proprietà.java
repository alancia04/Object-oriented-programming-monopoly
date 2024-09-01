package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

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
		ListaProprietà proprietà = ListaProprietà.valueOf(getNome().toUpperCase());
        String coloreAnsi = proprietà.getAnsiColor();
        String nomeColorato = coloreAnsi + proprietà.name();
	
		return nomeColorato + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento()
		+ ", Prezzo case:" + prezzoCase;

	}

}
