package it.univaq.disim.lpo.monopoliunivaq.core.service;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;

/**
 * Interfaccia funzionale implementata da tutte le caselle del tabellone.
 * <p>
 * Definisce il metodo principale per eseguire l'azione associata a una casella
 * quando un giocatore vi arriva.
 * </p>
 * 
 * @param <T> Tipo specifico di casella che estende {@link Casella}.
 */
@FunctionalInterface
public interface CasellaService<T extends Casella> {
	
    /**
     * Esegue l'azione principale della casella, che si attiva appena un
     * giocatore la raggiunge.
     * 
     * @param casella La casella sulla quale il giocatore si è fermato.
     * @param g Il giocatore che è arrivato sulla casella.
     * @param gioco L'istanza corrente del gioco.
     */
	public void azioni(T casella, Giocatore g, Gioco gioco);

}
