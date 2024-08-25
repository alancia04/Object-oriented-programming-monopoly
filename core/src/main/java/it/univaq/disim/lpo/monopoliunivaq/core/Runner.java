package it.univaq.disim.lpo.monopoliunivaq.core;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;

public class Runner {

public static void main(String[] args) {
	
		GiocoImpl gioco=new GiocoImpl(new Gioco());
		TabelloneImpl tabelloneImpl=new TabelloneImpl();

		gioco.iniziaPartita(tabelloneImpl);
		gioco.gioco(tabelloneImpl);	
		gioco.finePartita();
		
	}
}