package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;

/**
 * Rappresenta una proprietà nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleProprietà} e rappresenta una casella Proprietà
 * che può essere posseduta dai giocatori. 
 * Ogni proprietà ha un prezzo di acquisto e un prezzo di pagamento
 * associati. I giocatori possono aumentare l'affitto costruendo case sulla proprietà.
 * </p>
 * <p>
 * Ogni proprietà appartiene a una {@link ListaProprietà} differenziato da colore e numero associati.
 * </p>
 * @see ListaProprietà
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class Proprietà extends CaselleProprietà implements Comparable<Proprietà>{

	private int numCase;
	private int prezzoCase;
	private int affittoBase;
	private ListaProprietà valEnum;
	
	/**
	 * Costruisce una proprietà con i parametri specificati.
	 * 
	 * @param s Il nome della proprietà
	 * @param pA Il prezzo di acquisto della proprietà
	 * @param pP Il prezzo di pagamento (affitto base) della proprietà
	 * @param pC Il prezzo di costruzione di una casa sulla proprietà
	 * @param lp Il gruppo di proprietà a cui appartiene questa proprietà
	 * @param aB L'affitto base della proprietà senza case
	 */
	public Proprietà(String s, int pA, int pP, int pC, int aB, ListaProprietà ve) {
		super(s, pA, pP);
		numCase = 0;
		prezzoCase = pC;
		affittoBase = aB;
		valEnum = ve;
	}

	
	/**
	 * Restituisce il nome della proprietà con il colore ANSI associato.
	 * 
	 * @return Il nome della proprietà colorato con il suo codice ANSI
	 */
	@Override
	public String getNome() {
		ListaProprietà proprietà = ListaProprietà.valueOf(super.getNome());
		String coloreAnsi = proprietà.getAnsiColor();
		return coloreAnsi + proprietà + Colorato.RESET;
	}
	
	/**
	 * Restituisce il numero di case costruite sulla data proprietà.
	 * 
	 * @return Il numero di case costruite
	 */
	public int getNumCase() {
		return numCase;
	}
	
	/**
	 * Imposta il numero di case costruite sulla data proprietà.
	 * 
	 * @param n Il numero di case da impostare
	 */
	public void setNumCase(int n) {
		numCase = n;
	}
	
	/**
	 * Restituisce il prezzo per la costruzione di una casa sulla data proprietà.
	 * 
	 * @return Il prezzo per costruire una casa
	 */
	public int getPrezzoCase() {
		return prezzoCase;
	}
	
	/**
	 * Restituisce l'affitto base della proprietà, senza case.
	 * 
	 * @return L'affitto base della proprietà
	 */
	public int getAffittoBase() {
		return affittoBase;
	}
	
	public ListaProprietà getValEnum() {
		return valEnum;
	}
	
	@Override
	public int compareTo(Proprietà p) {
		// L'ordinamento è alfabetico sui codici ansi, così le proprietà con gli stessi
		// codici ansi verranno posizionate l'una di fianco all'altra
		String ansi1 = getValEnum().getAnsiColor();
		String ansi2 = p.getValEnum().getAnsiColor();
		for(int i = 0; i < ansi1.length(); i++) {
			if(ansi1.charAt(i) < ansi2.charAt(i))
				return -1;
			if(ansi1.charAt(i) > ansi2.charAt(i))
				return 1;
		}
		return 0;
	}
	
	/**
	 * Restituisce una rappresentazione in formato stringa della proprietà.
	 * 
	 * @return Una stringa contenente il nome colorato della proprietà, il prezzo di acquisto, 
	 * l'affitto e il prezzo delle case
	 */
	@Override
	public String toString() {
		//return String.format("%s - Prezzo: %d$ - Affitto: %d$ - Prezzo case: %d$", getNome(), getPrezzoAcquisto(),
				//getPrezzoPagamento(), prezzoCase);
		return super.toString() + String.format(" - Prezzo case: %d$", prezzoCase);
	}

}
