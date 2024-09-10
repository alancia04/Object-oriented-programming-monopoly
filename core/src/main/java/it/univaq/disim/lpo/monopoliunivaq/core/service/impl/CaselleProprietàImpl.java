package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

public class CaselleProprietàImpl{

	public static ListaCaselleProprietà getTipoProprietà (String nome) {
		
		for(ListaStazioni ls : ListaStazioni.values())
			if((ls.name()).equals(nome))
				return ListaCaselleProprietà.STAZIONE;
		for(ListaServizi ls : ListaServizi.values())
			if((ls.name()).equals(nome))
				return ListaCaselleProprietà.SERVIZIO;
		// Altrimenti è una proprietà
		return ListaCaselleProprietà.PROPRIETà;
		
	}
	
}
