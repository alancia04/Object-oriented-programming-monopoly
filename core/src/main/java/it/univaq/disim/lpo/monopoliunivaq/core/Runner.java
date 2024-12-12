package it.univaq.disim.lpo.monopoliunivaq.core;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.GiocoImpl;

/**
 * La classe {@code Runner} è il punto di ingresso per l'esecuzione dell'applicazione.
 * <p>
 * Il metodo {@link #main(String[])} crea un'istanza di {@link GiocoImpl} utilizzando una nuova
 * istanza di {@link Gioco} e avvia la partita chiamando il metodo {@link GiocoImpl#iniziaPartita()}.
 * </p>
 * 
 */
public class Runner {
	
	/**
     * Metodo principale per avviare l'applicazione.
     * <p>
     * Crea un'istanza di {@link GiocoImpl} con un nuovo oggetto {@link Gioco} e
     * inizia la partita utilizzando il metodo {@link GiocoImpl#iniziaPartita()}.
     * </p>
     * 
     * @param args Argomenti della riga di comando
     */
	public static void main(String[] args) {
        
		Gioco g = new Gioco();
		GiocoImpl gimpl = new GiocoImpl();
		gimpl.iniziaPartita(g);
	}
}