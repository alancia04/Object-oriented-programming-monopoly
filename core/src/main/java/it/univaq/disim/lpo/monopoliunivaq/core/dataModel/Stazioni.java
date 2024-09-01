package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Stazioni extends CaselleProprietà {
	
	public Stazioni(String s, int pA, int pP) {
		super(s, pA, pP);
	}
	
	public String toString() {
		ListaStazioni stazioni = ListaStazioni.valueOf(getNome());
        String coloreAnsi = stazioni.getAnsiColor();
        String nomeColorato = coloreAnsi + stazioni;
        String resetAnsi = "\u001B[0m";
        
        return nomeColorato + resetAnsi + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento();
	}

}
