package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.service.CaricatoreLista;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;

/**
 * Rappresenta un servizio nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe estende {@link CaselleProprietà} e rappresenta una casella Proprietà
 * che può essere posseduta dai giocatori. 
 * </p>
 * <p>
 * Ogni servizio ha un prezzo di acquisto e un prezzo di pagamento
 * associati. Il nome del servizio viene restituito con i colori ANSI per evidenziare la sua appartenenza
 * a una determinata lista. 
 * </p>
 * 
 * @see ListaServizi
 */
@SuppressWarnings("serial")	// Per serialVersionUID
public class Servizio extends CasellaProprieta {
	
	/**
	 * Costruisce una casella di servizio con il nome specificato, il prezzo di acquisto
	 * e il prezzo di pagamento (affitto).
	 * 
	 * @param s Il nome del servizio
	 * @param pA Il prezzo di acquisto del servizio
	 * @param pP Il prezzo di pagamento (affitto) del servizio
	 */
	public Servizio(String s, int pA, int pP) {
		super(s, pA, pP);
	}
	
	/**
	 * Restituisce il nome del servizio con il colore ANSI associato.
	 * <p>
	 * Ogni servizio ha un colore che rappresenta il suo gruppo, e questo metodo
	 * restituisce il nome del servizio formattato con il codice colore ANSI.
	 * </p>
	 * 
	 * @return Il nome del servizio colorato con il codice ANSI
	 */
	@Override
	public String getNome() {

        List<String> listaServizi = CaricatoreLista.caricaServizi();
        
        // Trova il nome del servizio  nella lista contenente già il colore ANSI
        String nomeServizio = listaServizi.stream()
                                          .filter(nome -> nome.contains(super.getNome())) // Filtra per il nome della casella
                                          .findFirst()
                                          .orElse(super.getNome());

        return nomeServizio + Colorato.RESET; 
    }
	
	/**
	 * Restituisce una rappresentazione in formato stringa del servizio.
	 * <p>
	 * La stringa include il nome del servizio colorato, il prezzo di acquisto e
	 * il prezzo di pagamento (affitto).
	 * </p>
	 * 
	 * @return Una stringa contenente le informazioni sul servizio
	 */
	@Override
	public String toString() {
        //return String.format("%s, Prezzo: %d$ - Affitto: %d$ x lancio", getNome(), getPrezzoAcquisto(), getPrezzoPagamento());
		return super.toString() + " x lancio";
	}


}
