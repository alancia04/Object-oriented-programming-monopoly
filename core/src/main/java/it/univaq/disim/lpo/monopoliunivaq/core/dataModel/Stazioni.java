package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaStazioni;

/**
 * Rappresenta una stazione nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleProprietà} e rappresenta una casella Proprietà
 * che può essere posseduta dai giocatori. 
 * </p>
 * <p>
 * Ogni stazione ha un prezzo di acquisto e un prezzo di pagamento
 * associati. Il nome della stazione viene restituito con i colori ANSI per evidenziare la sua appartenenza
 * a una determinata lista.
 * </p>
 * 
 * @see ListaStazioni
 */
@SuppressWarnings("serial") // Per serialVersionUID
public class Stazioni extends CaselleProprietà {
	
	/**
     * Costruisce una casella di stazione con il nome specificato, il prezzo di acquisto
     * e il prezzo di pagamento (affitto).
     * 
     * @param s Il nome della stazione
     * @param pA Il prezzo di acquisto della stazione
     * @param pP Il prezzo di pagamento (affitto) della stazione
     */
	public Stazioni(String s, int pA, int pP, ListaStazioni ve) {
		super(s, pA, pP, ve);
	}
	
	/**
     * Restituisce il nome della stazione con il colore ANSI associato.
     * <p>
     * Ogni stazione ha un colore che rappresenta il suo gruppo, e questo metodo
     * restituisce il nome della stazione formattato con il codice colore ANSI.
     * </p>
     * 
     * @return Il nome della stazione colorato con il codice ANSI
     */
	@Override
	public String getNome() {
		ListaStazioni stazioni = ListaStazioni.valueOf(super.getNome());
		String coloreAnsi = stazioni.getAnsiColor();
		return coloreAnsi + stazioni + Colorato.RESET;
	}
	
	/**
     * Restituisce una rappresentazione in formato stringa della stazione.
     * <p>
     * La stringa include il nome della stazione colorato, il prezzo di acquisto e
     * il prezzo di pagamento (affitto).
     * </p>
     * 
     * @return Una stringa contenente le informazioni sulla stazione
     */
	@Override
	public String toString() {
		return String.format("%s, Prezzo: %d$, Affitto: %d$", getNome(), getPrezzoAcquisto(), getPrezzoPagamento());
	}

}
