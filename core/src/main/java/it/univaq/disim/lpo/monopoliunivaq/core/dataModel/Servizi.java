package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Servizi extends CaselleProprietà {
	
	public Servizi(String s, int pA, int pP) {
		super(s,pA,pP);
	}
	
	@Override
	public String getNome() {
		ListaServizi servizi = ListaServizi.valueOf(super.getNome());
        String coloreAnsi = servizi.getAnsiColor();
        String resetAnsi = "\u001B[0m";
        return coloreAnsi + servizi + resetAnsi;
	}
	
	@Override
	public String toString() {
        return getNome() + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento();
	}


}
