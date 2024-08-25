package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Operazioni;

// Sarebbe da fare astratto ma dipende da come lo fa andrea,
// in caso è da cambiare ordinaGiocatori in GiocoImpl
public class GiocatoreImpl implements Dado, Operazioni{	

	public void aggiungiCase(int a) {
		
	}
	
	public boolean controlloSoldi() {
		return false;
	}
	
	public void bancarotta(List<Giocatore> l) {
		
	}
	
	public Giocatore risoluzioneScambio() {
		return null;
	}
	
	public void spostamento(int a) {
		
	}
	
	public void conseguenzaAcquistoProprietà(Giocatore g, CaselleProprietà c) {	//Con generics???
	
	}
	
	
	// Dado
	
	@Override
	public int lancioDadi() {
		Random dado=new Random();
		return dado.nextInt(6)+1;
	}
	
	@Override
	public void controllaDadi(int a, int b) {
		
	}
	
	
	// Operazioni
	
	@Override
	public void paga(Giocatore g, int a) {
		
	}
	
	@Override
	public void incassa(Giocatore g, int a) {
		
	}

}
