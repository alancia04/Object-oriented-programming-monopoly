package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una carta di tipo "Imprevisto" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Carta} e rappresenta le carte imprevisti che
 * possono essere pescate durante il gioco.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Imprevisto extends Carta {
	
    /**
     * Costruisce una carta Imprevisti con il nome specifico.
     * 
     * @param s Il nome della carta.
     */
	public Imprevisto(String s) {
		super(s);
	}
    /**
     * Restituisce una rappresentazione in formato stringa del nome della carta.
     * 
     * @return Il nome della carta.
     */
	@Override
	public String toString() {
		return getNome().toString();
	}	

}

