package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una casella di tipo "Tasse" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CasellaAzione} e rappresenta una casella del tabellone
 * dove i giocatori devono pagare una tassa quando vi atterrano.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Tassa extends CasellaAzione {
	
    /**
     * Costruttore della casella Tasse.
     * 
     * @param s Nome della casella.
     */
	public Tassa(String s) {
		super(s);
	}
	
    /**
     * Restituisce una rappresentazione in formato stringa della casella Tasse.
     * 
     * @return La rappresentazione stringa della casella Tasse.
     */
	@Override
	public String toString() {
		return getNome().toString();
	}


}
