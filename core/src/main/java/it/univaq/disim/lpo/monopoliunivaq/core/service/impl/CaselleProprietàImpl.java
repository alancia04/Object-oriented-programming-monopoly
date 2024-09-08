package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

public class CaselleProprietàImpl{

	// DA RIVEDERE
	public static ListaCaselleProprietà getTipoProprietà (CaselleProprietà proprietà) {
		
		for(ListaStazioni ls : ListaStazioni.values())
			if(("\u001b[1m\u001B[30m"+ls.name()+"\u001B[0m").equals(proprietà.getNome()))
				return ListaCaselleProprietà.STAZIONE;
		for(ListaServizi ls : ListaServizi.values())
			if(("\u001b[1m\u001b[38;5;6m"+ls.name()+"\u001B[0m").equals(proprietà.getNome()))
				return ListaCaselleProprietà.SERVIZIO;
		// Altrimenti è una proprietà
		return ListaCaselleProprietà.PROPRIETà;
		
	}
	
}
