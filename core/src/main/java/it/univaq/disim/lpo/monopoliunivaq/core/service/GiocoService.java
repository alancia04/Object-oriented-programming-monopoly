package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;

/**
 * Interfaccia che definisce i metodi per il salvataggio e il caricamento di una partita.
 * <p>
 * Questa interfaccia è utilizzata per gestire i dati di gioco,
 * consentendo di salvare lo stato corrente della partita in un file e di caricare
 * una partita salvata precedentemente.
 * </p>
 * 
 */
public interface GiocoService {
	
	/**
	 * Salva la partita in corso su un nuovo file.
	 * 
	 * @param gioco Lo stato corrente della partita da salvare.
	 */
	public void salvaPartita(Gioco gioco);
	
	/**
	 * Carica una partita di un file esistente
	 * 
	 * @return Lo stato della partita caricata.
	 */
	public Gioco caricaPartita();

}
