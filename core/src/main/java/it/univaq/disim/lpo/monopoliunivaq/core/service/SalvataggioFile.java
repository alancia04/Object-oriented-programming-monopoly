package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.io.IOException;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;

/**
 * Interfaccia con metodi per il salvataggio/caricamento di una partita
 */
public interface SalvataggioFile {
	
	/**
	 * Metodo per il salvataggio della partita in corso in un nuovo file
	 * @param gVaribile Gioco da salvare in un file
	 * @param fileNome del file in cui salvare la partita
	 * @throws CloneNotSupportedException
	 * @throws IOException
	 * @throws ClassNotFoundException
	 */
	public void salvaPartita(Gioco g, String file)throws CloneNotSupportedException, IOException, ClassNotFoundException;
	/**
	 * Metodo per il caricamento di una partita salvata in un file esistemte
	 * @param fileNome del file da caricare
	 * @return Variabile Gioco contenente tutti i dati della partita
	 * da caricare
	 * @throws CloneNotSupportedException
	 * @throws IOException
	 * @throws ClassNotFoundException
	 */
	public Gioco caricaPartita(String file)throws CloneNotSupportedException, IOException, ClassNotFoundException;


}
