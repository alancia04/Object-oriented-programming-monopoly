package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;

/**
 * Classe astratta che rappresenta una casella nel gioco MonopoliUnivaq.
 * <p>
 * Ogni casella ha un nome e rappresenta una posizione su cui i giocatori
 * possono fermarsi durante il loro turno. Questa classe funge da base per
 * tutte le caselle presenti sul tabellone, incluse {@link Proprietà}, {@link Stazioni}, 
 * {@link Servizi}, e {@link CaselleAzioni}.
 * </p>
 * <p>
 * La classe implementa l'interfaccia {@link Serializable}, permettendo alle sue sottoclassi 
 * di essere serializzate.
 * </p>
 * 
 * @see Proprietà
 * @see Stazioni
 * @see Servizi
 * @see CaselleAzioni
 * @serial
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class Casella implements Serializable{
	
	private String nome;
	
	/**
	 * Costruisce un casella con il nome specificato.
	 * 
	 * @param s Il nome della casella
	 */
	public Casella(String s) {
		nome=s;
	}
	
	/**
	 * Restituisce il nome della casella.
	 * 
	 * @return Il nome della casella come stringa
	 */
	public String getNome() {
		return nome.toString();
	}

}
