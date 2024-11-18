package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;

/**
 * Interfaccia che definisce i metodi per il salvataggio e il caricamento di una partita.
 * <p>
 * Questa interfaccia è utilizzata per gestire i dati di gioco,
 * consentendo di salvare lo stato corrente della partita e di caricarne uno salvato in precedenza.
 * </p>
 * 
 */
public interface SalvataggioFile {
	
	/**
	 * Salva la partita in corso su un nuovo file
	 */
	public void salvaPartita(Gioco gioco);
	
	/**
	 * Carica una partita di un file esistente
	 */
	public Gioco caricaPartita();


}
