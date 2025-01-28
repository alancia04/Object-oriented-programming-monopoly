package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.io.Serializable;

/**
 * Classe astratta che rappresenta una casella nel gioco MonopoliUnivaq.
 * <p>
 * Ogni casella ha un nome e rappresenta una posizione su cui i giocatori
 * possono fermarsi durante il loro turno. Questa classe funge da base per
 * tutte le caselle presenti sul tabellone, incluse {@link Proprieta}, {@link Stazione}, 
 * {@link Servizio}, e {@link CasellaAzione}.
 * </p>
 * <p>
 * La classe implementa l'interfaccia {@link Serializable}, permettendo alle sue sottoclassi 
 * di essere serializzate.
 * </p>
 * 
 * @serial
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class Casella implements Serializable{
	
	/**
	 * Il nome della casella.
	 */
	private String nome;
	
	/**
	 * Costruisce un casella con il nome specificato.
	 * 
	 * @param s Il nome della casella.
	 */
	public Casella(String s) {
		nome = s;
	}
	
	/**
	 * Restituisce il nome della casella.
	 * 
	 * @return Il nome della casella come stringa.
	 */
	public String getNome() {
		return nome;
	}

}
