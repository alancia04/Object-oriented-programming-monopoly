package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Operazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class GiocatoreImpl implements Dado, Operazioni {

	/**
	 * Questo metodo controlla se un giocatore ha la quantità di soldi necessaria
	 * prima di pagare
	 * 
	 * @param g     Giocatore che deve pagare
	 * @param costo Soldi da pagare
	 * @return True se ha abbastanza soldi, false altrimenti
	 */
	public boolean controlloSoldi(Giocatore g, int costo) {
		return (g.getPortafoglio() >= costo);
	}
	
	/**
	 * Restituisce la lista delle proprieta possedute dal giocatore.
	 * 
	 * @return La lista delle proprieta
	 */
	public List<Proprieta> getMyProprieta (Giocatore g) {
		List<Proprieta> nuovaLista = new ArrayList<>();
		Iterator<CaselleProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CaselleProprieta a = it.next();
			if (CaselleProprietaImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.PROPRIETA))
				nuovaLista.add((Proprieta)a);
		}
		Collections.sort(nuovaLista);
		return nuovaLista;
	}

	/**
	 * Restituisce la lista dei servizi possedute dal giocatore.
	 * 
	 * @return La lista dei servizi
	 */
	public List<Servizi> getMyServizi (Giocatore g) {
		List<Servizi> nuovaLista = new ArrayList<>();
		Iterator<CaselleProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CaselleProprieta a = it.next();
			if (CaselleProprietaImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.ABBONAMENTO))
				nuovaLista.add((Servizi)a);
		}
		return nuovaLista;
	}
	
	/**
	 * Restituisce la lista delle stazioni possedute dal giocatore.
	 * 
	 * @return La lista delle stazioni
	 */
	public List<Stazioni> getMyStazioni (Giocatore g) {
		List<Stazioni> nuovaLista = new ArrayList<>();
		Iterator<CaselleProprieta> it = g.getMyCaselle().iterator();
		while (it.hasNext()) {
			CaselleProprieta a = it.next();
			if (CaselleProprietaImpl.getTipoProprieta(a).equals(ListaCaselleProprieta.CONSOLE))
				nuovaLista.add((Stazioni)a);
		}
		return nuovaLista;
	}
	
	/**
	 * Manda in bancarotta un giocatore eliminandolo dalla lista di giocatori e
	 * facendo tornare acquistabili le sue proprietà
	 * 
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @param g     Giocatore che si trova in bancarotta
	 */
	public void bancarotta(Giocatore g, Gioco gioco) {
		// FORSE FARE UN METODO DI SUPPORTO PER NON RIPETERE LE STESSE AZIONI,
		// MA SAREBBE UNA COSA DA FARE IN TUTTO IL PROGRAMMA, E DAL PUNTO DI VISTA
		// PROGETTUALE NON è EFFETTIVAMENTE UN METODO DI GIOCATOREIMPL, IO LO
		// CHIEDEREI AL PROF

		// Uso gli iterator per modificare elementi di una lista mentre itero su di essa
		Iterator<Proprieta> i = getMyProprieta(g).iterator();
		while (i.hasNext()) {
			Proprieta p = i.next();
			p.setAcquistabile(true);
			i.remove();

			ProprietaImpl pi = new ProprietaImpl();
			pi.aggiornaPrezzo(g, p);
		}

		Iterator<Stazioni> it = getMyStazioni(g).iterator();
		while (it.hasNext()) {
			Stazioni p = it.next();
			p.setAcquistabile(true);
			it.remove();

			StazioniImpl pi = new StazioniImpl();
			pi.aggiornaPrezzo(g, p);
		}

		Iterator<Servizi> ite = getMyServizi(g).iterator();
		while (ite.hasNext()) {
			Servizi p = ite.next();
			p.setAcquistabile(true);
			ite.remove();

			ServiziImpl pi = new ServiziImpl();
			pi.aggiornaPrezzo(g, p);
		}

		TastieraSingleton.aggiornaLog(String.format("\n" + Colorato.ROSSO + 
				"Il giocatore %s è stato eliminato! " + Colorato.RESET, g.getNome()));

		// Rimuove il giocatore dalla lista
		gioco.getGiocatori().remove(g);
	}

	/**
	 * Permette di concludere lo scambio tra 2 giocatori
	 * 
	 * @param mod
	 * @param mittente
	 * @param destinatario
	 * @param sProposta
	 * @param sRichiesta
	 * @param pProposta
	 * @param pRichiesta
	 * @param gimpl
	 */
	public <U extends CaselleProprieta> void risoluzioneScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, U pProposta, U pRichiesta, Gioco gioco) {

		if (mod == ModScambi.VENDERE) {
			// mittente cede pProposta, incassa sRichiesta
			// destinatario prende pProposta, paga sRichiesta
			try {
				paga(destinatario, sRichiesta, true, gioco);
			} catch (SoldiInsufficientiException e) {
				System.out.println("\nLo scambio è stato annullato!");
				return;
			}
			// Verifica se il destinatario è ancora in partita dopo il pagamento
			if (gioco.getGiocatori().contains(destinatario)) {
				// Incassa e trasferisci la proprietà
				incassa(mittente, sRichiesta);
				aggiungiProprieta(mittente, pProposta, false);
				aggiungiProprieta(destinatario, pProposta, true);
			}

		} else if (mod == ModScambi.COMPRARE) {
			// mittente prende pRichiesta, paga sProposta
			// destinatario cede pRichiesta, incassa sProposta
			try {
				paga(mittente, sProposta, true, gioco);
			} catch (SoldiInsufficientiException e) {
				System.out.println("\nLo scambio è stato annullato!");
				return;
			}
			// Incassa e trasferisci la proprietà
			incassa(destinatario, sProposta);
			aggiungiProprieta(destinatario, pRichiesta, false);
			aggiungiProprieta(mittente, pRichiesta, true);

		} else if (mod == ModScambi.SCAMBIARE) {
			// mittente cede pProposta, prende pRichiesta
			// destinatario prende pProposta, cede pRichiesta
			aggiungiProprieta(mittente, pProposta, false);
			aggiungiProprieta(destinatario, pProposta, true);

			aggiungiProprieta(destinatario, pRichiesta, false);
			aggiungiProprieta(mittente, pRichiesta, true);
		}

		TastieraSingleton.aggiornaLog("\n~ ~ ~ ~ ~ Lo scambio si è concluso! ~ ~ ~ ~ ~");
	}

	/**
	 * Questo metodo lancia 2 dadi, il giocatore così si sposta sul tabellone e
	 * viene attivata la casella sulla quale arriva, se i 2 dadi hanno lo stesso
	 * numero allora il giocatore può tirare nuovamente, altrimenti ha la
	 * possibilità di decidere quale azione compiere prima di passare il turno
	 * 
	 * @param g     Giocatore di turno
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void spostamento(Giocatore g, Gioco gioco) {
		gioco.getTabellone().getVia().setPosizionePartenza(g.getPosizione());
		// Verifica se il giocatore è in prigione
		if (g.getInPrigione()) {
			TabelloneImpl tip = new TabelloneImpl();
			tip.attivaCasella(g, gioco); // attiva il metodo azioni di prigione
			return;
		}

		// Lancia i dadi
		int dado1 = lancioDadi();
		int dado2 = lancioDadi();
		TastieraSingleton.aggiornaLog(String.format("\n%s ha fatto %d e %d", g.getNome(), dado1, dado2));

		// Aggiorna la posizione del giocatore
		g.setPosizione((g.getPosizione() + dado1 + dado2) % gioco.getTabellone().getCorrispondenza().size());
		gioco.getTabellone().getVia().setPosizioneArrivo(g.getPosizione());
		
		// Verifica se il giocatore ha passato il Via
		if (g.getPosizione() !=0) {
			ViaImpl vi = new ViaImpl();
			vi.azioni(g, gioco);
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
			if (controllaDadi(dado1, dado2) && gioco.getGiocatori().contains(g)) {
				System.out.println(String.format("\n\n%s lancia nuovamente i dadi", g.getNome()));
				spostamento(g, gioco); // Rilancia i dadi
			} else {
				// Chiamata a mosseTurno solo se non ha già eseguito le mosse
				getUmanoVirtualeImpl(g).mosseTurno(g, gioco);
			}
		}
	}

	/**
	 * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un
	 * giocatore aggiungendola alla sua lista di proprietà e rendendola non più
	 * acquistabile
	 * 
	 * @param <T>
	 * @param g
	 * @param proprietà
	 * @param gimpl
	 */
	public <T extends CaselleProprieta> void conseguenzaAcquistoProprieta(Giocatore g, T proprietà, Gioco gioco) {

		// Il metodo paga gestisce il pagamento e la vendita di proprietà se necessario
		try {
			paga(g, proprietà.getPrezzoAcquisto(), true, gioco);
		} catch (SoldiInsufficientiException e) {
			TastieraSingleton.aggiornaLog(e.getMessage());
			return;
		}
		
		// Contrassegna la proprietà come non più acquistabile
		proprietà.setAcquistabile(false);
		// Aggiunge la proprietà alla collezione del giocatore
		aggiungiProprieta(g, proprietà, true);
	}

	public <T extends CaselleProprieta> void aggiungiProprieta(Giocatore g, T proprietà, boolean aggiungi) {
		CaselleProprietaService impl = null;

		if (CaselleProprietaImpl.getTipoProprieta(proprietà).equals(ListaCaselleProprieta.PROPRIETA)) {
			if (aggiungi) {
				g.getMyCaselle().add((Proprieta) proprietà);
				// Ordina le proprietà dopo averle aggiunte alla lista del giocatore
				Collections.sort(getMyProprieta(g));
			} else {
				ProprietaImpl pi = new ProprietaImpl();
				if (pi.controllaGruppo(g, (Proprieta) proprietà))
					TastieraSingleton.aggiornaLog(String.format(
							"\n%s ha perso la terzina di %s!"
									+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
							g.getNome(), proprietà.getNome()));
				g.getMyCaselle().remove((Proprieta) proprietà);
			}			
			impl = new ProprietaImpl();
		} else if (CaselleProprietaImpl.getTipoProprieta(proprietà).equals(ListaCaselleProprieta.CONSOLE)) {
			if (aggiungi) {
				g.getMyCaselle().add((Stazioni) proprietà);
			} else {
				g.getMyCaselle().remove((Stazioni) proprietà);
			}
			impl = new StazioniImpl();
		} else { // if
					// (CaselleProprietàImpl.getTipoProprietà(proprietà).equals(ListaCaselleProprietà.ABBONAMENTI))
					// {
			if (aggiungi) {
				g.getMyCaselle().add((Servizi) proprietà);
			} else {
				g.getMyCaselle().remove((Servizi) proprietà);
			}
			impl = new ServiziImpl();
		}
		TastieraSingleton
				.aggiornaLog((aggiungi) ? String.format("\n%s ora possiede %s", g.getNome(), proprietà.getNome())
						: String.format("\n%s non possiede più %s", g.getNome(), proprietà.getNome()));
		impl.aggiornaPrezzo(g, proprietà);
	}

	/**
	 * 
	 * @param g
	 * @return
	 */
	public GiocatoreService getUmanoVirtualeImpl(Giocatore g) {
		return (g.getIsVirtuale()) ? new VirtualeImpl() : new UmanoImpl();
	}

	// Dado

	/**
	 * Questo metodo lancia un dado
	 */
	@Override
	public int lancioDadi() {
		UniformRandomProvider dado = RandomSource.WELL_1024_A.create();
		return dado.nextInt(6) + 1;
	}

	/**
	 * Questo metodo controlla se 2 dadi sono uguali (hanno lo stesso numero)
	 * 
	 * @param dado1
	 * @param dado2
	 * @return
	 */
	@Override
	public boolean controllaDadi(int dado1, int dado2) {
		return (dado1 == dado2);
	}

	// Operazioni

	/**
	 * Questo metodo permette ad un giocatore di pagare, ma se non ha abbastanza
	 * soldi deve vendere delle proprietà (se disdire == true, pui rinunciare a
	 * pagare)
	 * 
	 * @param g
	 * @param costo
	 * @param gimpl
	 */
	@Override
	public void paga(Giocatore g, int costo, boolean disdire, Gioco gioco) throws SoldiInsufficientiException {
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			TastieraSingleton.aggiornaLog(String.format("\nIl giocatore %s ha pagato %d$ e ora ha %d$\n", g.getNome(),
					costo, g.getPortafoglio()));
		} else {
			if (disdire && !g.getIsVirtuale()) {
				System.out.println("\n\nNon hai abbastanza soldi per pagare." + "\n0: Pago vendendo le mie proprietà"
						+ "\n1: Rinuncio");
				int n = TastieraSingleton.prendiInput(0, 1);
				if (n == 1) {
					throw new SoldiInsufficientiException(String.format("%s ha rinunciato a pagare", g.getNome()));
				} // else if(n == 0) vai avanti
			}
			TastieraSingleton.aggiornaLog(String.format(
					"\nIl giocatore %s non ha abbastanza soldi e deve ipotecare delle proprietà finché non riuscirà a pagare",
					g.getNome()));
			System.out.println(
					"\n(ipotecando una proprietà, questa tornerà disponibile sul tabellone e si riceverà la metà del suo prezzo originale)");
			try {
				getUmanoVirtualeImpl(g).vendiProprietà(g, costo, gioco);
			} catch (NoProprietaException e) {
				System.out.println(e.getMessage());
				bancarotta(g, gioco);
				throw new SoldiInsufficientiException("");
			}
		}
	}

	/**
	 * Questo metodo permette ad un giocatore di incassare soldi
	 * 
	 * @param g
	 * @param guadagno
	 */
	@Override
	public void incassa(Giocatore g, int guadagno) {
		g.setPortafoglio(g.getPortafoglio() + guadagno);
		TastieraSingleton.aggiornaLog(String.format("\nIl giocatore %s ha incassato %d$ e ora ha %d$", g.getNome(),
				guadagno, g.getPortafoglio()));
	}
}