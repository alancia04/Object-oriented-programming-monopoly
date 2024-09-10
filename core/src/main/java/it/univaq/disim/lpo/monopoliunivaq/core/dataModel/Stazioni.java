package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

@SuppressWarnings("serial") // Per serialVersionUID
public class Stazioni extends CaselleProprietà {

	public Stazioni(String s, int pA, int pP) {
		super(s, pA, pP);
	}

	@Override
	public String getNomeColorato() {
		ListaStazioni stazioni = ListaStazioni.valueOf(getNome());
		String coloreAnsi = stazioni.getAnsiColor();
		String resetAnsi = "\u001B[0m";
		return coloreAnsi + stazioni + resetAnsi;
	}

	@Override
	public String toString() {
		return getNomeColorato() + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento();
	}

}
