package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Rappresenta una carta di tipo "Imprevisti" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Carte} e rappresenta le carte imprevisti che
 * possono essere pescate durante il gioco
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Imprevisti extends Carte {
	
    /**
     * Costruisce una carta Imprevisti con il nome specifico.
     * 
     * @param s Il nome della carta
     */
	public Imprevisti(String s) {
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

