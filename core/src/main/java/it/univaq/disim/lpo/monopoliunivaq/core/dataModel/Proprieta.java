package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una proprietà nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CasellaProprieta} e rappresenta una casella Proprietà
 * che può essere posseduta dai giocatori. 
 * Ogni proprietà ha un prezzo di acquisto e un prezzo di pagamento associati. 
 * I giocatori possono aumentare l'affitto costruendo case sulla proprietà.
 * </p>
 * 
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class Proprieta extends CasellaProprieta implements Comparable<Proprieta> {
	
	/**
	 * Il numero di case costruite sulla proprietà.
	 */
	private int numCase;
	
	/**
	 * Il prezzo della casa che può essere costruita sulla proprietà.
	 */
	private int prezzoCase;
	
	/**
	 * L'affitto della proprietà senza case che un giocatore deve pagare.
	 */
	private int affittoBase;

	/**
	 * Costruisce una proprietà con i parametri specificati.
	 * 
	 * @param s      Il nome della proprietà.
	 * @param pA     Il prezzo di acquisto della proprietà.
	 * @param pP     Il prezzo di pagamento (affitto base) della proprietà.
	 * @param pC     Il prezzo di costruzione di una casa sulla proprietà.
	 * @param aB     L'affitto base della proprietà senza case.
	 * @param colore Il colore della proprieta.
	 */
	public Proprieta(String s, int pA, int pP, int pC, int aB, String colore) {
		super(s, pA, pP, colore);
		numCase = 0;
		prezzoCase = pC;
		affittoBase = aB;
	}

	/**
	 * Restituisce il nome della proprietà con il colore ANSI associato.
	 * 
	 * @return Il nome della proprietà colorato con il suo codice ANSI.
	 */
	@Override
	public String getNome() {
		// Usa il colore associato nella mappa
		return getColore() + super.getNome() + Colorato.RESET;
	}

	/**
	 * Restituisce il numero di case costruite sulla data proprietà.
	 * 
	 * @return Il numero di case costruite.
	 */
	public int getNumCase() {
		return numCase;
	}

	/**
	 * Imposta il numero di case costruite sulla data proprietà.
	 * 
	 * @param n Il numero di case da impostare.
	 */
	public void setNumCase(int n) {
		numCase = n;
	}

	/**
	 * Restituisce il prezzo per la costruzione di una casa sulla data proprietà.
	 * 
	 * @return Il prezzo per costruire una casa.
	 */
	public int getPrezzoCase() {
		return prezzoCase;
	}

	/**
	 * Restituisce l'affitto base della proprietà, senza case.
	 * 
	 * @return L'affitto base della proprietà.
	 */
	public int getAffittoBase() {
		return affittoBase;
	}

	/**
	 * Compara il colore di una proprietà con un'altra.
	 * 
	 * @param p Proprieta da comparare con il this. 
	 * @return un intero maggiore di 0, minore di 0 o uguale a 0.
	 */
	@Override
	public int compareTo(Proprieta p) {
		return this.getColore().compareTo(p.getColore());
	}

	/**
	 * Restituisce una rappresentazione in formato stringa della proprietà.
	 * 
	 * @return Una stringa contenente il nome colorato della proprietà, il prezzo di
	 *         acquisto, l'affitto e il prezzo delle case.
	 */
	@Override
	public String toString() {
		// return String.format("%s - Prezzo: %d$ - Affitto: %d$ - Prezzo case: %d$",
		// getNome(), getPrezzoAcquisto(),
		// getPrezzoPagamento(), prezzoCase);
		return super.toString() + String.format(" - Prezzo case: %d$", prezzoCase);
	}

}
