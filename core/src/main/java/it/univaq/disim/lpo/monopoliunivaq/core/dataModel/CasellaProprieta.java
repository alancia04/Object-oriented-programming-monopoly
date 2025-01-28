package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Classe astratta che rappresenta una casella Proprietà nel MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link Casella} e rappresenta una casella
 * che può essere acquistata e pagata dai giocatori. Ogni casella di proprietà ha un prezzo
 * di acquisto e un prezzo di pagamento, oltre alla possibilità di essere acquistata.
 * </p>
 * <p>
 * Essendo una classe astratta, CaselleProprietà fornisce le basi per le sottoclassi:
 * Proprietà, Stazioni e Servizi.
 * </p>
 * 
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class CasellaProprieta extends Casella {
	
	/**
	 * Indica il prezzo di acquisto della casella Proprietà.
	 */
	private int prezzoAcquisto;
	
	/**
	 * Indica il prezzo di affitto della casella Proprietà.
	 */
	private int prezzoPagamento;
	
	/**
	 * Indica se la casella Proprietà è acquistabile o meno.
	 */
	private boolean acquistabile;
	
	/**
	 * Indica il colore della casella Proprietà.
	 */
	private String colore;

	/**
	 * Costruisce una casella Proprietà con il nome, il prezzo di acquisto e il
	 * prezzo di pagamento.
	 * 
	 * @param s  Il nome della casella.
	 * @param pA Il prezzo di acquisto della casella.
	 * @param pP Il prezzo di pagamento della casella.
	 * @param c  Il colore della casella.
	 */
	public CasellaProprieta(String s, int pA, int pP, String c) {
		super(s);
		prezzoAcquisto = pA;
		prezzoPagamento = pP;
		acquistabile = true;
		colore = c;
	}

	/**
	 * Restituisce il prezzo di acquisto della casella.
	 * 
	 * @return Il prezzo di acquisto della casella.
	 */
	public int getPrezzoAcquisto() {
		return prezzoAcquisto;
	}

	/**
	 * Restituisce il prezzo di pagamento della casella.
	 * 
	 * @return Il prezzo di pagamento della casella.
	 */
	public int getPrezzoPagamento() {
		return prezzoPagamento;
	}

	/**
	 * Imposta il prezzo di pagamento della casella.
	 * 
	 * @param p Il prezzo di pagamaneto da impostare.
	 */
	public void setPrezzoPagamento(int p) {
		prezzoPagamento = p;
	}

	/**
	 * Restituisce se la casella è acquistabile.
	 * 
	 * @return True se la casella è acquistabile, false altrimenti.
	 */
	public boolean getAcquistabile() {
		return acquistabile;
	}

	/**
	 * Imposta se la casella è acquistabile.
	 * 
	 * @param b True se la casella deve essere acquistabile, false altrimenti.
	 */
	public void setAcquistabile(boolean b) {
		acquistabile = b;
	}

	/**
	 * Restituisce in formato stringa il nome della casella Proprietà.
	 * 
	 * @return Il nome, formato stringa, della casella Proprietà.
	 */
	public String getNomeStringa() {
		return super.getNome();
	}

	/**
	 * Restituisce il colore associato alla casella proprietà
	 * 
	 * @return Il colore della proprietà.
	 */
	public String getColore() {
		return colore;
	}

	/**
	 * Restituisce una rappresentazione in formato stringa della casella Proprietà.
	 * 
	 * @return Una stringa contenente il nome della proprietà, il prezzo di acquisto
	 *         e l'affitto.
	 */
	@Override
	public String toString() {
		return String.format("%s, Prezzo: %d$ - Affitto: %d$", getNome(), getPrezzoAcquisto(), getPrezzoPagamento());
	}

}
