package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una casella di tipo "Via" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CasellaAzione} e rappresenta una casella del tabellone
 * che può avere una posizione di partenza e di arrivo specifiche.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Via extends CasellaAzione {
	
	/**
	 * La casella "Via" come punto di partenza.
	 */
	private int posizionePartenza;
	
	/**
	 * La casella "Via" come punto di arrivo.
	 */
	private int posizioneArrivo;
	
    /**
     * Costruttore della casella Via.
     * 
     * @param s Nome della casella.
     */
	public Via(String s) {
		super(s);
	}
	
    /**
     * Restituisce la posizione di partenza della casella Via.
     * 
     * @return La posizione di partenza.
     */
	public int getPosizionePartenza() {
		return posizionePartenza;
	}
	
    /**
     * Imposta la posizione di partenza della casella Via.
     * 
     * @param p La nuova posizione di partenza.
     */
	public void setPosizionePartenza(int p) {
		this.posizionePartenza=p;
	}
	
    /**
     * Restituisce la posizione di arrivo della casella Via.
     * 
     * @return La posizione di arrivo.
     */
	public int getPosizioneArrivo() {
		return posizioneArrivo;
	}
	
    /**
     * Imposta la posizione di arrivo della casella Via.
     * 
     * @param p La nuova posizione di arrivo.
     */
	public void setPosizioneArrivo(int p) {
		this.posizioneArrivo=p;
	}

    /**
     * Restituisce una rappresentazione in formato stringa della casella Via.
     * 
     * @return La rappresentazione stringa della casella Via.
     */	
	@Override
	public String toString() {
		return getNome().toString();
	}

}
