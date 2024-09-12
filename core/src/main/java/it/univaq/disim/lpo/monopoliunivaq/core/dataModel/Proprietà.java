package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaProprietà;
/**
 * Rappresenta una proprietà nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleProprietà} e rappresenta una casella di proprietà
 * che può essere posseduta dai giocatori. 
 * Ogni proprietà ha un prezzo di acquisto e un prezzo di pagamento
 * associati. I giocatori possono aumentare l'affitto costruendo case sulla proprietà.
 * </p>
 * <p>
 * Ogni proprietà appartiene a un gruppo di proprietà, differenziato da colore e numero associati.
 * </p>
 * 
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class Proprietà extends CaselleProprietà {

	private int numCase;
	private int prezzoCase;
	private ListaProprietà listaProprietà;
	private int affittoBase;
	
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
	public Proprietà(String s, int pA, int pP, int pC, ListaProprietà lp, int aB) {
		super(s, pA, pP);
		numCase = 0;
		prezzoCase = pC;
		listaProprietà = lp;
		affittoBase = aB;
	}
	
	/**
	 * Restituisce il nome della proprietà con il colore ANSI associato.
	 * 
	 * @return Il nome della proprietà colorato con il suo codice ANSI
	 */
	@Override
	public String getNomeColorato() {
		ListaProprietà proprietà = ListaProprietà.valueOf(getNome());
		String coloreAnsi = proprietà.getAnsiColor();
		String resetAnsi = "\u001B[0m";
		return coloreAnsi + proprietà + resetAnsi;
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
	 * Restituisce il colore associato al gruppo di proprietà a cui appartiene la data proprietà.
	 * 
	 * @return Il colore del gruppo di proprietà
	 */
	public Color getColor() {
		return listaProprietà.getColor();
	}
	
	/**
	 * Restituisce l'affitto base della proprietà, senza case.
	 * 
	 * @return L'affitto base della proprietà
	 */
	public int getAffittoBase() {
		return affittoBase;
	}
	
	/**
	 * Restituisce il numero associato a questa proprietà nella lista di appartenenza.
	 * 
	 * @return Il numero della proprietà nel gruppo
	 */
	public int getNumero() {
		return listaProprietà.getNumero();
	}
	
	/**
	 * Restituisce una rappresentazione in formato stringa della proprietà.
	 * 
	 * @return Una stringa contenente il nome colorato della proprietà, il prezzo di acquisto, 
	 * l'affitto e il prezzo delle case
	 */
	@Override
	public String toString() {
		return String.format("%s - Prezzo: %d - Affitto: %d - Prezzo case: %d", getNomeColorato(), getPrezzoAcquisto(),
				getPrezzoPagamento(), prezzoCase);

	}

}
