package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Classe astratta che rappresenta una carta nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleAzioni} e funge da base per tutte le
 * carte presenti nel gioco. Le carte possono introdurre eventi speciali o azioni 
 * che influenzano il corso della partita.
 * </p>
 * <p>
 * Le sottoclassi di Carte definiranno le azioni specifiche
 * che devono essere eseguite quando una carta viene pescata o utilizzata nel gioco.
 * </p>
 * 
 * @see CaselleAzioni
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
