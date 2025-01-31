package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Scambio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione astratta della classe Giocatore, che fornisce i metodi di servizio per la gestione delle azioni 
 * di un giocatore all'interno di un gioco da tavolo.
 * <p>
 * La classe implementa l'interfaccia GiocatoreService che definisce le operazioni che un giocatore può compiere.
 * </p>
 * 
 */
public abstract class GiocatoreAbstractImpl implements GiocatoreService {

	/**
	 * Questo metodo controlla se un giocatore ha la quantità di soldi necessaria
	 * prima di pagare.
	 * 
	 * @param g     Il giocatore che deve pagare.
     * @param costo L'importo da pagare.
	 * @return True se il giocatore ha abbastanza soldi, false altrimenti.
	 */
	@Override
	public boolean controlloSoldi(Giocatore g, int costo) {
		return (g.getPortafoglio() >= costo);
	}
	
	/**
	 * Controlla se il giocatore può uscire dalla prigione
	 * Il giocatore può uscire pagando una somma o lanciando i dadi.
	 * 
	 * @param g 	Il giocatore che deve uscire dalla prigione.
	 * @param gioco L'istanza del gioco corrente.
	 * @return True se il giocatore può uscire dalla prigione, false altrimenti.
	 */
	@Override
	public boolean controllaTurno(Giocatore g, Gioco gioco) {
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		TabelloneImpl ti = new TabelloneImpl();
		
		// Se il giocatore ha trascorso 3 turni in prigione, paga per uscire
		if (g.getTurniInPrigione() >= 4) {
			try {
				gi.paga(g, 75, false, gioco);
			} catch (SoldiInsufficientiException e) {}
			return true;
		} else {
			// Turno 0 sicuro non esce
			if (g.getTurniInPrigione() >= 1) {
				
				// Il giocatore tenta di uscire lanciando i dadi
				int primoLancio = ti.lancioDadi();
				int secondoLancio = ti.lancioDadi();
				TerminaleSingleton.aggiornaLog(String.format("\nLancio dei dadi: %d e %d. ", primoLancio, secondoLancio));
				TerminaleSingleton.longSleep();
				
				// Verifica se i due lanci dei dadi sono uguali
				if (ti.controllaDadi(primoLancio, secondoLancio)) {
					return true; // Il giocatore esce dalla prigione
				}
			}
			
			// Incrementa i turni in prigione se il giocatore non riesce ad uscire
			g.setTurniInPrigione(g.getTurniInPrigione() + 1);
			return false; // Il giocatore rimane in prigione
		}	
	}
	
	/**
	 * Restituisce la lista delle proprietà possedute dal giocatore.
	 * 
	 * @param g	Il giocatore del quale si vuole la lista di proprietà.
	 * @return La lista ordinata delle proprietà possedute dal giocatore.
	 */
	@Override
	public List<Proprieta> getMyProprieta (Giocatore g) {
		List<Proprieta> nuovaLista = new ArrayList<>();
		Iterator<CasellaProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CasellaProprieta a = it.next();
			if (CasellaProprietaAbstractImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.PROPRIETA))
				nuovaLista.add((Proprieta)a);
		}
		Collections.sort(nuovaLista);
		return nuovaLista;
	}
	
	/**
	 * Restituisce la lista dei servizi possedute dal giocatore.
	 * 
	 * @param g	Il giocatore del quale si vuole la lista dei servizi.
	 * @return La lista dei servizi posseduti dal giocatore.
	 */
	@Override
	public List<Servizio> getMyServizi (Giocatore g) {
		List<Servizio> nuovaLista = new ArrayList<>();
		Iterator<CasellaProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CasellaProprieta a = it.next();
			if (CasellaProprietaAbstractImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.ABBONAMENTO))
				nuovaLista.add((Servizio)a);
		}
		return nuovaLista;
	}
	
	/**
	 * Restituisce la lista delle stazioni possedute dal giocatore.
	 * 
	 * @param g	Il giocatore del quale si vuole la lista delle stazioni.
	 * @return La lista delle stazioni possedute dal giocatore.
	 */
	@Override
	public List<Stazione> getMyStazioni (Giocatore g) {
		List<Stazione> nuovaLista = new ArrayList<>();
		Iterator<CasellaProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CasellaProprieta a = it.next();
			if (CasellaProprietaAbstractImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.CONSOLE))
				nuovaLista.add((Stazione)a);
		}
		return nuovaLista;
	}
	
	/**
	 * Gestisce l'uscita del giocatore dalla prigione, ripristinando il suo stato iniziale.
	 * 
	 * @param g	Il giocatore che esce di prigione.
	 */
	@Override
	public void esciPrigione (Giocatore g) {
		g.setInPrigione(false); 
		g.setTurniInPrigione(0); // Reset dei turni in prigione
	}
	
	/**
	 * Manda in bancarotta un giocatore eliminandolo dalla lista di giocatori e
	 * facendo tornare acquistabili le sue proprietà.
	 * 
	 * @param g     Giocatore che si trova in bancarotta.
	 * @param gioco L'istanza del gioco corrente.
	 */
	@Override
	public void bancarotta(Giocatore g, Gioco gioco) {
		// Uso gli iterator per modificare elementi di una lista mentre itero su di essa
		Iterator<CasellaProprieta> i = g.getMyCaselle().iterator();
		while (i.hasNext()) {
			CasellaProprieta p = i.next();
			p.setAcquistabile(true);
			i.remove();

			CasellaProprietaService pi = (CasellaProprietaService)CasellaServiceFactory.getCasellaService(p.getClass());
			pi.aggiornaPrezzo(g, p);
		}

		TerminaleSingleton.aggiornaLog(String.format("\n" + Colorato.ROSSO + 
				"Il giocatore %s è stato eliminato! " + Colorato.RESET, g.getNome()));
		TerminaleSingleton.longSleep();

		// Rimuove il giocatore dalla lista
		gioco.getGiocatori().remove(g);
	}

	/**
	 * Permette di concludere lo scambio tra 2 giocatori in base alle variabili dell'oggetto Scambio. 
	 * 
	 * @param s	Lo scambio da concludere.
	 */
	@Override
	public void risoluzioneScambio(Scambio s) {

		if (s.getMod() == ModScambi.VENDERE) {
			// mittente cede pProposta, incassa sRichiesta
			// destinatario prende pProposta, paga sRichiesta
			try {
				paga(s.getDestinatario(), s.getsRichiesta(), true, s.getGioco());
			} catch (SoldiInsufficientiException e) {
				System.out.println("\nLo scambio è stato annullato!");
				TerminaleSingleton.longSleep();
				return;
			}
			// Verifica se il destinatario è ancora in partita dopo il pagamento
			if (s.getGioco().getGiocatori().contains(s.getDestinatario())) {
				// Incassa e trasferisci la proprietà
				incassa(s.getMittente(), s.getsRichiesta());
				aggiungiProprieta(s.getMittente(), s.getpProposta(), false);
				aggiungiProprieta(s.getDestinatario(), s.getpProposta(), true);
			}

		} else if (s.getMod() == ModScambi.COMPRARE) {
			// mittente prende pRichiesta, paga sProposta
			// destinatario cede pRichiesta, incassa sProposta
			try {
				paga(s.getMittente(), s.getsProposta(), true, s.getGioco());
			} catch (SoldiInsufficientiException e) {
				System.out.println("\nLo scambio è stato annullato!");
				TerminaleSingleton.longSleep();
				return;
			}
			// Incassa e trasferisci la proprietà
			incassa(s.getDestinatario(), s.getsProposta());
			aggiungiProprieta(s.getDestinatario(), s.getpRichiesta(), false);
			aggiungiProprieta(s.getMittente(), s.getpRichiesta(), true);

		} else if (s.getMod() == ModScambi.SCAMBIARE) {
			// mittente cede pProposta, prende pRichiesta
			// destinatario prende pProposta, cede pRichiesta
			aggiungiProprieta(s.getMittente(), s.getpProposta(), false);
			aggiungiProprieta(s.getDestinatario(), s.getpProposta(), true);

			aggiungiProprieta(s.getDestinatario(), s.getpRichiesta(), false);
			aggiungiProprieta(s.getMittente(), s.getpRichiesta(), true);
		}

		TerminaleSingleton.aggiornaLog("\n~ ~ ~ ~ ~ Lo scambio si è concluso! ~ ~ ~ ~ ~");
		TerminaleSingleton.longSleep();
	}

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
	@Override
	public void spostamento(Giocatore g, Gioco gioco) {
		TabelloneImpl tip = new TabelloneImpl();
		gioco.getTabellone().getVia().setPosizionePartenza(g.getPosizione());
		// Verifica se il giocatore è in prigione
		if (g.getInPrigione()) {
			tip.attivaCasella(g, gioco); // attiva il metodo azioni di prigione
			return;
		}

		// Lancia i dadi
		int dado1 = tip.lancioDadi();
		int dado2 = tip.lancioDadi();
		TerminaleSingleton.aggiornaLog(String.format("\n%s ha fatto %d e %d", g.getNome(), dado1, dado2));
		TerminaleSingleton.shortSleep();

		// Aggiorna la posizione del giocatore
		g.setPosizione((g.getPosizione() + dado1 + dado2) % gioco.getTabellone().getCorrispondenza().size());
		System.out.println(tip.stampaTabellone(gioco));
		TerminaleSingleton.longSleep();
		gioco.getTabellone().getVia().setPosizioneArrivo(g.getPosizione());
		// Verifica se il giocatore ha passato il Via
		if (g.getPosizione() != 0) {
			ViaImpl vi = new ViaImpl();
			vi.azioni(gioco.getTabellone().getVia(), g, gioco);
		}
		
		// Attiva la casella su cui il giocatore è arrivato
		TabelloneImpl ti = new TabelloneImpl();
		ti.attivaCasella(g, gioco);

		// Se il giocatore è stato eliminato, interrompe il turno
		if (!gioco.getGiocatori().contains(g)) {
			return;
		}

		// Controlla se il giocatore è in prigione
		if (!g.getInPrigione()) {
			// Controlla se il giocatore può rilanciare i dadi (se ha fatto un doppio) e se
			// non è in bancarotta
			if (tip.controllaDadi(dado1, dado2) && gioco.getGiocatori().contains(g)) {
				if (!g.getIsVirtuale()) {
					System.out.println("\n\nHai fatto doppio!");
					System.out.println("\n\nPremi INVIO per lanciare nuovamente i dadi");
					TerminaleSingleton.enter(); 
				}
				System.out.println(String.format("\n\n%s lancia nuovamente i dadi", g.getNome()));
				TerminaleSingleton.longSleep();
				spostamento(g, gioco); // Rilancia i dadi
			} else {
				// Chiamata a mosseTurno solo se non ha già eseguito le mosse
				GiocatoreServiceFactory.getGiocatoreService(g.getClass()).mosseTurno(g, gioco);
			}
		}
	}

	/**
	 * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un
	 * giocatore aggiungendola alla sua lista di proprietà e rendendola non più
	 * acquistabile.
	 * 
	 * @param g	        Il giocatore che ha acquistato la proprieta.
	 * @param proprietà	La proprietà che è stata acquistata.
	 * @param gioco 	L'istanza del gioco corrente.
	 */
	@Override
	public <T extends CasellaProprieta> void conseguenzaAcquistoProprieta(Giocatore g, T proprietà, Gioco gioco) {

		// Il metodo paga gestisce il pagamento e la vendita di proprietà se necessario
		try {
			paga(g, proprietà.getPrezzoAcquisto(), true, gioco);
		} catch (SoldiInsufficientiException e) {
			TerminaleSingleton.aggiornaLog(e.getMessage());
			TerminaleSingleton.longSleep();
			return;
		}
		
		// Contrassegna la proprietà come non più acquistabile
		proprietà.setAcquistabile(false);
		// Aggiunge la proprietà alla collezione del giocatore
		aggiungiProprieta(g, proprietà, true);
	}
	
	/**
	 * Questo metodo verifica il tipo della casella, poi aggiunge o rimuove la
	 * proprieta dalla lista del giocatore a seconda se aggiungi sia true (aggiunge)
	 * oppure false (rimuove).
	 * 
	 * @param g			Il giocatore al quale va aggiunta/rimossa la proprietà.
	 * @param proprietà	La proprietà da aggiungere/rimuovere.
	 * @param aggiungi	True se la proprietà è da aggiungere, false se è da rimuovere.
	 */
	@Override
	public <T extends CasellaProprieta> void aggiungiProprieta(Giocatore g, T proprietà, boolean aggiungi) {
		CasellaProprietaService impl = null;

		if (CasellaProprietaAbstractImpl.getTipoProprieta(proprietà).equals(ListaCaselleProprieta.PROPRIETA)) {
			if (aggiungi) {
				g.getMyCaselle().add((Proprieta) proprietà);
				// Ordina le proprietà dopo averle aggiunte alla lista del giocatore
				Collections.sort(getMyProprieta(g));
			} else {
				ProprietaImpl pi = new ProprietaImpl();
				if (pi.controllaGruppo(g, (Proprieta) proprietà)) {
					// Carica la mappa delle terzine
			        Map<String, List<String>> mappaTerzine = CaricatoreLista.caricaTerzine();
			        // Ottieni la lista delle righe per il colore specificato
			        List<String> righeColore = mappaTerzine.get(proprietà.getColore());					        
			        // Prendi la prima riga come nome della terzina
		            String terzina = righeColore.get(0);
		            TerminaleSingleton.aggiornaLog(String.format("\n%s ha perso la terzina di %s!"
							+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
							g.getNome(), terzina));
				}
				TerminaleSingleton.shortSleep();
				g.getMyCaselle().remove((Proprieta) proprietà);
			}			
			impl = new ProprietaImpl();
		} else if (CasellaProprietaAbstractImpl.getTipoProprieta(proprietà).equals(ListaCaselleProprieta.CONSOLE)) {
			if (aggiungi) {
				g.getMyCaselle().add((Stazione) proprietà);
			} else {
				g.getMyCaselle().remove((Stazione) proprietà);
			}
			impl = new StazioneImpl();
		} else {
			if (aggiungi) {
				g.getMyCaselle().add((Servizio) proprietà);
			} else {
				g.getMyCaselle().remove((Servizio) proprietà);
			}
			impl = new ServizioImpl();
		}
		TerminaleSingleton
				.aggiornaLog((aggiungi) ? String.format("\n%s ora possiede %s", g.getNome(), proprietà.getNome())
						: String.format("\n%s non possiede più %s", g.getNome(), proprietà.getNome()));
		TerminaleSingleton.longSleep();
		impl.aggiornaPrezzo(g, proprietà);
	}

	// Operazioni

	/**
	 * Questo metodo permette ad un giocatore di pagare, ma se non ha abbastanza
	 * soldi deve vendere delle proprietà fino a quando non avrà abbastanza soldi;
	 * se disdire == true, può rinunciare a pagare invece di vendere delle proprietà.
	 * 
	 * @param g			Il giocatore che deve pagare.
	 * @param costo		Importo da pagare.
	 * @param disdire	se True permette al giocatore di rinunciare a pagare.
	 * @param gioco		L'istanza del gioco corrente.
	 * @throws SoldiInsufficientiException	Se il giocatore non possiede abbastanza soldi.
	 */
	@Override
	public void paga(Giocatore g, int costo, boolean disdire, Gioco gioco) throws SoldiInsufficientiException {
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			TerminaleSingleton.aggiornaLog(String.format("\nIl giocatore %s ha pagato %d$ e ora ha %d$\n", g.getNome(),
					costo, g.getPortafoglio()));
			TerminaleSingleton.shortSleep();
		} else {
			if (disdire && !g.getIsVirtuale()) {
				List<String> list = new ArrayList<>();
				System.out.println("\n\nNon hai abbastanza soldi per pagare.");
				list.add("Pago vendendo le mie proprietà");
				list.add("Rinuncio");
				int n = TerminaleSingleton.inputMultiplo(list);
				if (n == 1) {
					throw new SoldiInsufficientiException(String.format("%s ha rinunciato a pagare", g.getNome()));
				} // else if(n == 0) vai avanti
			}
			TerminaleSingleton.aggiornaLog(String.format(
					"\nIl giocatore %s non ha abbastanza soldi e deve ipotecare delle proprietà finché non riuscirà a pagare",
					g.getNome()));
			System.out.println(
					"\n(ipotecando una proprietà, questa tornerà disponibile sul tabellone e si riceverà la metà del suo prezzo originale)");
			try {
				GiocatoreServiceFactory.getGiocatoreService(g.getClass()).vendiProprietà(g, costo, gioco);
			} catch (NoProprietaException e) {
				System.out.println(e.getMessage());
				bancarotta(g, gioco);
				throw new SoldiInsufficientiException("");
			}
		}
	}

	/**
	 * Questo metodo permette ad un giocatore di incassare soldi.
	 * 
	 * @param g			Il giocatore che incassa.
	 * @param guadagno 	Importo da incassare.
	 */
	@Override
	public void incassa(Giocatore g, int guadagno) {
		g.setPortafoglio(g.getPortafoglio() + guadagno);
		TerminaleSingleton.aggiornaLog(String.format("\nIl giocatore %s ha incassato %d$ e ora ha %d$", g.getNome(),
				guadagno, g.getPortafoglio()));
		TerminaleSingleton.shortSleep();
	}
}