package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

/**
 * Classe astratta che rappresenta una casella di proprietà nel MonopoliUnivaq.
 * <p>
 * La classe {@code CaselleProprietà} estende {@link Casella} e rappresenta una casella
 * che può essere acquistata e pagata dai giocatori. Ogni casella di proprietà ha un prezzo
 * di acquisto e un prezzo di pagamento, oltre alla possibilità di essere acquistata.
 * </p>
 * <p>
 * Essendo una classe astratta, {@code CaselleProprietà} fornisce le basi per le sottoclassi:
 * proprietà, stazioni e servizi.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class CaselleProprietà extends Casella {
	
	private int prezzoAcquisto;
	private int prezzoPagamento;
	private boolean acquistabile;
	
	/**
	 * Costruisce una casella Proprietà con il nome, il prezzo di acquisto e il prezzo di pagamento.
	 * 
	 * @param s Il nome della casella
	 * @param pA Il prezzo di acquisto della casella
	 * @param pP Il prezzo di pagamento della casella
	 */
	public CaselleProprietà(String s, int pA, int pP) {
		super(s);
		prezzoAcquisto = pA;
		prezzoPagamento = pP;
		acquistabile = true;
	}
	
	/**
	 * Restituisce il prezzo di acquisto della casella.
	 * 
	 * @return Il prezzo di acquisto della casella
	 */
	public int getPrezzoAcquisto() {
		return prezzoAcquisto;
	}
	
	/**
	 * Restituisce il prezzo di pagamento della casella.
	 * 
	 * @return Il prezzo di pagamento della casella
	 */
	public int getPrezzoPagamento() {
		return prezzoPagamento;
	}
	
	/**
	 * Imposta il prezzo di pagamento della casella.
	 * 
	 * @param  p Il prezzo di pagamaneto da impostare
	 */
	public void setPrezzoPagamento(int p) {
		prezzoPagamento=p;
	}
	
	/**
	 * Restituisce se la casella è acquistabile.
	 * 
	 * @return True se la casella è acquistabile, false altrimenti
	 */
	public boolean getAcquistabile() {
		return acquistabile;
	}
	
	/**
	 * Imposta se la casella è acquistabile.
	 * 
	 * @param b True se la casella deve essre acquistabile, false altrimenti
	 */
	public void setAcquistabile(boolean b) {
		acquistabile=b;
	}

	/**
	 * Restituisce il nome colorato della casella Proprietà.
	 * Questo metodo è astratto e sarà implementato dalle sottoclassi.
	 * 
	 * @return Il nome colorato della casella di proprietà
	 */
	public abstract String getNomeColorato();

}
