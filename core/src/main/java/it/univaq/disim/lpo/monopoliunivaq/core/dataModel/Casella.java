package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;

/**
 * Classe astratta che rappresenta una casella nel MonopoliUnivaq.
 * <p>
 * Ogni casella ha un nome e rappresenta una posizione su cui i giocatori
 * possono fermarsi durante il proprio turno. Questa classe funge da base per
 * tutte le caselle del tabellone, incluse Proprietà, Stazioni, Servizi, e caselle Azioni.
 * </p>
 * 
 * <p>
 * Questa classe implementa {@link Serializable}, consentendo alle sue
 * sottoclassi di essere serializzabili.
 * </p>
 * 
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
