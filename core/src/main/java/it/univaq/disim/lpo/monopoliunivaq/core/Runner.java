package it.univaq.disim.lpo.monopoliunivaq.core;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

public class Runner {

public static void main(String[] args) {
	
		GiocoImpl gioco=new GiocoImpl(new Gioco());
		gioco.iniziaPartita();
		gioco.gioco();	
		gioco.finePartita();
		
	}
}