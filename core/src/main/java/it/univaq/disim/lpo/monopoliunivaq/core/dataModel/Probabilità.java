package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Rappresenta una carta di tipo "Probabilità" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Carte} e rappresenta le carte probabilità che
 * possono essere estratte durante il gioco.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Probabilità extends Carte {
	
    /**
     * Costruisce una carta Probabilità con il nome specificato.
     * 
     * @param s Il nome della carta
     */
	public Probabilità(String s) {
		super(s);
	}
	
	 /**
     * Restituisce una rappresentazione in formato stringa del nome della carta.
     * 
     * @return Il nome della carta
     */
	@Override
	public String toString() {
		return getNome().toString();
	}	

}
