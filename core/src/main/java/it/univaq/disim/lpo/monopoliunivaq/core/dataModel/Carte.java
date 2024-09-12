package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Classe astratta che rappresenta una carta nel MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleAzioni} e funge da base per tutte le
 * carte nel gioco.
 * </p>
 * <p>
 * Le sottoclassi di Carte definiranno azioni specifiche
 * che devono essere eseguite quando una carta viene utilizzata nel gioco.
 * </p>
 *
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class Carte extends CaselleAzioni {
	
	/**
	 * Costruisce una carta con il nome specificato.
	 * 
	 * @param s Il nome della carta
	 */
	public Carte(String s) {
		super(s);
	}

}
