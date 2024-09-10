package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

@SuppressWarnings("serial") // Per serialVersionUID
public class Proprietà extends CaselleProprietà {

	private int numCase;
	private int prezzoCase;
	private ListaProprietà listaProprietà;
	private int affittoBase;

	public Proprietà(String s, int pA, int pP, int pC, ListaProprietà lp, int aB) {
		super(s, pA, pP);
		numCase = 0;
		prezzoCase = pC;
		listaProprietà = lp;
		affittoBase = aB;
	}
	
	@Override
	public String getNomeColorato() {
		ListaProprietà proprietà = ListaProprietà.valueOf(getNome());
		String coloreAnsi = proprietà.getAnsiColor();
		String resetAnsi = "\u001B[0m";
		return coloreAnsi + proprietà + resetAnsi;
	}
	
	public int getNumCase() {
		return numCase;
	}

	public void setNumCase(int n) {
		numCase = n;
	}

	public int getPrezzoCase() {
		return prezzoCase;
	}

	public Color getColor() {
		return listaProprietà.getColor();
	}

	public int getAffittoBase() {
		return affittoBase;
	}
	
	public int getNumero() {
		return listaProprietà.getNumero();
	}

	@Override
	public String toString() {
		return String.format("%s - Prezzo: %d - Affitto: %d - Prezzo case: %d", getNomeColorato(), getPrezzoAcquisto(),
				getPrezzoPagamento(), prezzoCase);

	}

}
