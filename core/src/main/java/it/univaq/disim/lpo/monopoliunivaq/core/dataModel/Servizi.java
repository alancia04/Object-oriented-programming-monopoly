package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Servizi extends CaselleProprietà {
	
	public Servizi(String s, int pA, int pP) {
		super(s,pA,pP);
	}

	@Override
	public String toString() {
		ListaServizi servizi = ListaServizi.valueOf(getNome());
        String coloreAnsi = servizi.getAnsiColor();
        String nomeColorato = coloreAnsi + servizi;
        String resetAnsi = "\u001B[0m";
        
        return nomeColorato + resetAnsi + ", Prezzo: " + getPrezzoAcquisto() + ", Affitto: " + getPrezzoPagamento();
	}


}
