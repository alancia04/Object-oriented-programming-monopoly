package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;
/**
 * Classe astratta che rappresenta una casella Azione nel MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Casella} ed è la base per tutte le caselle che
 * comportano azioni speciali o eventi nel gioco.
 * Le caselle Azioni influenzano
 * il gioco attraverso regole e comportamenti specifici definiti nelle sottoclassi.
 * </p>
 * <p>
 * Essendo una classe astratta, CaselleAzioni fornisce una struttura comune per le
 * sue sottoclassi concrete, tra cui: {@link Carta}, {@link Prigione}, {@link Tasse} e {@link Via}.
 * </p>

 * 
 * @see Casella
 * @see Carta
 * @see Prigione
 * @see Tasse
 * @see Via
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class CaselleAzioni extends Casella {
	
	/**
	 * Costruisce una casella Azione con il nome specificato.
	 * 
	 * @param s Il nome della casella Azione
	 */
	public CaselleAzioni(String s) {
		super(s);
	}

}
