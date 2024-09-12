package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;
/**
 * Classe astratta che rappresenta una casella di azione nel MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Casella} ed è la base per tutte le caselle che
 * comportano azioni speciali o eventi nel gioco, incluse Imprevisti e Probabilità.
 * Le caselle di azione influenzano il gioco con regole e comportamenti specifici.
 * </p>
 * <p>
 * Le sottoclassi di {@code CaselleAzioni} definiranno le specifiche azioni o
 * eventi che devono essere eseguiti quando un giocatore si trova su queste caselle.
 * </p>
 * 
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
