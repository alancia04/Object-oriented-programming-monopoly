package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una casella di tipo "Prigioni" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleAzioni} e rappresenta una casella speciale
 * che gestisce il comportamento dei giocatori quando finiscono in prigione.
 * </p>
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Prigioni extends CaselleAzioni {
	
	/**
     * Costruisce una casella Prigioni con il nome specificato.
     * 
     * @param s Il nome della casella
     */
	public Prigioni(String s) {
		super(s);
	}
    
    /**
     * Restituisce una rappresentazione in formato stringa del nome della casella.
     * 
     * @return Il nome della casella
     */
	@Override
	public String toString() {
		return getNome().toString();
	}

}
