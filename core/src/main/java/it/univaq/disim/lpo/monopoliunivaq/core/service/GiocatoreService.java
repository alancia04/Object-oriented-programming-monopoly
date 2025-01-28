package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.util.List;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Scambio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;

/**
 * Interfaccia che definisce i metodi comuni a UmanoImpl e VirtualeImpl,
 * ma con diverse implementazioni.
 * <p>
 * Questa interfaccia contiene i metodi utilizzati da entrambe le classi "UmanoImpl" e "VirtualeImpl",
 * con logiche di implementazione specifiche a seconda del tipo di giocatore.
 * </p>
 * 
 */
public interface GiocatoreService {
	
	/**
	 * Gestisce le mosse del turno del giocatore.
	 * <p>
	 * Questo metodo viene utilizzato per eseguire le azioni del giocatore nel corso del suo turno,
	 * come il lancio dei dadi e lo spostamento sul tabellone.
	 * </p>
	 * 
	 * @param g Giocatore che sta eseguendo il turno.
	 * @param gioco L'istanza del gioco corrente.
	 */
	public void mosseTurno(Giocatore g, Gioco gioco);
	
	/**
	 * Gestisce la proposta di uno scambio di caselle Proprietà.
	 * <p>
	 * Questo metodo permette al giocatore di proporre uno scambio di casella Proprietà
	 * con un altro giocatore durante la partita.
	 * </p>
	 * 
	 * @param g     Il giocatore che sta proponendo lo scambio.
	 * @param gioco L'istanza del gioco corrente.
	 * @param <T>   Il tipo generico che estende {@link CasellaProprieta}.
	 * @throws NoProprietaException Se il giocatore non ha caselle Proprietà da scambiare.
	 */
	public <T extends CasellaProprieta> void propostaScambio(Giocatore g, Gioco gioco) throws NoProprietaException; 
	
	/**
	 * Gestisce la vendita di una casella Proprietà.
	 * <p>
	 * Questo metodo permette al giocatore di vendere una proprietà in cambio di denaro.
	 * </p>
	 * 
	 * @param g Il giocatore che sta vendendo la proprietà.
	 * @param costo La somma di denaro ricevuta dalla vendita.
	 * @param gioco L'istanza del gioco corrente.
	 * @throws NoProprietaException Se il giocatore non possiede caselle Proprietà da vendere.
	 */
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException;
	
	/**
	 * Gestisce l'uscita del giocatore dalla prigione, ripristinando il suo stato
	 * 
	 * @param g Il giocatore che esce dalla prigione.
	 */
	public void esciPrigione (Giocatore g);
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * Il giocatore può uscire pagando una somma o lanciando i dadi.
	 * 
	 * @param g     Il giocatore che deve uscire dalla prigione.
	 * @param gioco L'istanza del gioco corrente.
	 * @return True se il giocatore può uscire dalla prigione, false altrimenti.
	 */
	public boolean controllaTurno(Giocatore g, Gioco gioco);
	
	/**
	 * Gestisce la risposta a una proposta di scambio.
	 * <p>
	 * Questo metodo elabora una proposta di scambio tra due giocatori, inclusa la somma di denaro e/o
	 * le proprietà coinvolte nello scambio.
	 * </p>
	 * 
	 * @param s La classe {@link Scambio} contenente i dettagli della proposta di scambio.
	 */
	public void rispostaScambio(Scambio s);
	
	/**
	 * Questo metodo controlla se un giocatore ha la quantità di soldi necessaria
	 * prima di pagare.
	 * 
	 * @param g     Giocatore che deve pagare.
	 * @param costo Soldi da pagare.
	 * @return True se il giocatore ha abbastanza soldi, false altrimenti.
	 */
	public boolean controlloSoldi(Giocatore g, int costo);
	
	/**
	 * Restituisce la lista delle proprieta possedute dal giocatore.
	 * 
	 * @param g Il giocatore del quale si vuole la lista delle proprieta
	 * @return 	La lista ordinata delle proprietà possedute dal giocatore.
	 */
	public List<Proprieta> getMyProprieta (Giocatore g);
	
	/**
	 * Restituisce la lista dei servizi possedute dal giocatore.
	 * 
	 * @param g Il giocatore del quale si vuole la lista dei servizi
	 * @return 	La lista dei servizi posseduti dal giocatore.
	 */
	public List<Servizio> getMyServizi (Giocatore g);
	
	/**
	 * Restituisce la lista delle stazioni possedute dal giocatore.
	 * 
	 * @param g Il giocatore del quale si vuole la lista delle stazioni.
	 * @return 	La lista delle stazioni possedute dal giocatore.
	 */
	public List<Stazione> getMyStazioni (Giocatore g);
	
	/**
	 * Manda in bancarotta un giocatore eliminandolo dalla lista di giocatori e
	 * facendo tornare acquistabili le sue proprietà.
	 * 
	 * @param g     Giocatore che si trova in bancarotta.
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void bancarotta(Giocatore g, Gioco gioco);
	
	/**
	 * Permette di concludere lo scambio tra 2 giocatori.
	 * 
	 * @param s	Lo scambio in esecuzione.
	 */
	public void risoluzioneScambio(Scambio s);
	
	/**
	 * Gestisce lo spostamento di un giocatore sul tabellone.
     * <p>
     * Questo metodo include il lancio di dadi e l'attivazione della casella di destinazione.
     * Se i due dadi mostrano lo stesso numero, il giocatore può tirare di nuovo.
     * </p>
	 * 
	 * @param g     Il giocatore di turno.
	 * @param gioco L'istanza del gioco corrente.
	 */
	public void spostamento(Giocatore g, Gioco gioco);

	/**
	 * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un
	 * giocatore aggiungendola alla sua lista di proprietà e rendendola non più
	 * acquistabile.
	 * 
	 * @param g	        Il giocatore che ha acquistato la proprieta.
	 * @param proprietà	La proprietà che è stata acquistata.
	 * @param gioco 	L'istanza del gioco corrente.
	 * @param <T>   Il tipo generico che estende {@link CasellaProprieta}.
	 */
	public <T extends CasellaProprieta> void conseguenzaAcquistoProprieta(Giocatore g, T proprietà, Gioco gioco);
	
	/**
	 * Questo metodo verifica il tipo della casella, poi aggiunge o rimuove la
	 * proprieta dalla lista del giocatore a seconda se aggiungi sia true (aggiunge)
	 * oppure false (rimuove).
	 * 
	 * @param g			Il giocatore al quale va aggiunta/rimossa la proprietà.
	 * @param proprietà	La proprietà da aggiungere/rimuovere.
	 * @param aggiungi	True se la proprietà è da aggiungere, false se è da rimuovere.
	 * @param <T>   Il tipo generico che estende {@link CasellaProprieta}.
	 */
	public <T extends CasellaProprieta> void aggiungiProprieta(Giocatore g, T proprietà, boolean aggiungi);
	
	/**
	 * Questo metodo permette ad un giocatore di pagare, ma se non ha abbastanza
	 * soldi deve vendere delle proprietà (se disdire == true, puoi rinunciare a
	 * pagare).
	 * 
	 * @param g			Il giocatore che deve pagare.
	 * @param costo		Importo da pagare.
	 * @param disdire	True permette al giocatore di rinunciare a pagare.
	 * @param gioco		L'istanza del gioco corrente.
	 * @throws SoldiInsufficientiException	Se il giocatore non possiede abbastanza soldi.
	 */
	public void paga(Giocatore g, int costo, boolean disdire, Gioco gioco) throws SoldiInsufficientiException;
	
	/**
	 * Questo metodo permette ad un giocatore di incassare soldi.
	 * 
	 * @param g			Il giocatore che incassa.
	 * @param guadagno 	Importo da incassare.
	 */
	public void incassa(Giocatore g, int guadagno);

}
