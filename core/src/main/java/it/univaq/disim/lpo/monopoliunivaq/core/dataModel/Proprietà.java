package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Proprietà extends CaselleProprietà {
	
	private int numCase;
	private int prezzoCase;
    private ListaProprietà listaProprietà;	
    
	public Proprietà(String s, int pA, int pP, int pC, ListaProprietà lp) {
		super(s, pA, pP);
		numCase=0;
		prezzoCase = pC;
		listaProprietà = lp;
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
	
	public Color getColor() {
		return listaProprietà.getColor();
	}

	@Override
	public String toString() {
		ListaProprietà proprietà = ListaProprietà.valueOf(getNome().toUpperCase());
        String coloreAnsi = proprietà.getAnsiColor();
        String nomeColorato = coloreAnsi + proprietà;
        String resetAnsi = "\u001B[0m";
	
		return nomeColorato + resetAnsi + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento()
		+ ", Prezzo case: " + prezzoCase;

	}

}
