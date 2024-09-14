package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Comparator;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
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
	 * Mostra al giocatore le sue caselle Proprietà
	 * 
	 * @param g Giocatore del quale verranno stampate le proprietà
	 */
	public void stampaProprietà(Giocatore g) {
		StringBuilder sb = new StringBuilder();
		if (g.getMyProprietà().isEmpty()) {
			sb.append("\nNon hai proprietà");
		} else {
			sb.append("\nQueste sono le tue Proprietà:");
			g.getMyProprietà().stream().sorted(Comparator.comparingInt(Proprietà::getNumero))
					.forEach(p -> sb.append(String.format("%s, ", p.getNome())));
			sb.delete(sb.length() - 2, sb.length() - 1); // Elimina ", "
		}
		if (g.getMyServizi().isEmpty()) {
			sb.append("\nNon hai servizi");
		} else {
			System.out.println("\nQueste sono i tuoi Servizi:");
			g.getMyServizi().stream().forEach(s -> sb.append(String.format("%s, ", s.getNome())));
			sb.delete(sb.length() - 2, sb.length() - 1); // Elimina ", "
		}
		if (g.getMyStazioni().isEmpty()) {
			sb.append("\nNon hai stazioni");
		} else {
			sb.append("\nQueste sono le tue Stazioni:");
			g.getMyStazioni().stream().forEach(st -> sb.append(String.format("%s, ", st.getNome())));
			sb.delete(sb.length() - 2, sb.length() - 1); // Elimina ", "
		}
		System.out.println(sb);
	}

	/**
	 * Manda in bancarotta un giocatore eliminandolo dalla lista di
	 * giocatori e facendo tornare acquistabili le sue proprietà
	 * 
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 * @param g Giocatore che si trova in bancarotta
	 */
	public void bancarotta(GiocoImpl gimpl, Giocatore g) {
		g.getMyProprietà().forEach(p -> {
			p.setAcquistabile(true);
			p.setNumCase(0);
			g.getMyProprietà().remove(p);
		});
		g.getMyServizi().forEach(s -> {
			s.setAcquistabile(true);
			g.getMyServizi().remove(s);
		});
		g.getMyStazioni().forEach(st -> {
			st.setAcquistabile(true);
			g.getMyStazioni().remove(st);
		});
		// CONTROLL0
		// if (!g.getMyProprietà().isEmpty() || !g.getMyServizi().isEmpty() ||
		// !g.getMyStazioni().isEmpty())
		// System.out.println("\u001b[1m\u001b[38;5;196mLA LISTA DEL GIOCATORE NON È
		// VUOTA\u001B[0m");

		TastieraSingleton.aggiornaLog(String.format(
				"\nIl giocatore %s è stato eliminato !", g.getNome()));
		
		// Rimuove il giocatore dalla lista
		gimpl.getGioco().getGiocatori().remove(g);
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
	public void risoluzioneScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl) {

		if (mod == ModScambi.VENDERE) {
			// mittente cede pProposta, incassa sRichiesta
			// destinatario prende pProposta, paga sRichiesta
			incassa(mittente, sRichiesta);
			try {
				paga(destinatario, sRichiesta, gimpl, false);
			} catch (SoldiInsufficientiException e) {}

			aggiungiProprietà(mittente, pProposta, false);
			aggiungiProprietà(destinatario, pProposta, true);
		} else if (mod == ModScambi.COMPRARE) {
			// mittente prende pRichiesta, paga sProposta
			// destinatario cede pRichiesta, incassa sProposta
			incassa(destinatario, sProposta);
			try {
				paga(mittente, sProposta, gimpl, false);
			} catch (SoldiInsufficientiException e) {}

			aggiungiProprietà(mittente, pRichiesta, true);
			aggiungiProprietà(destinatario, pRichiesta, false);
		} else if (mod == ModScambi.SCAMBIARE) {
			// mittente cede pProposta, prende pRichiesta
			// destinatario prende pProposta, cede pRichiesta
			aggiungiProprietà(mittente, pProposta, false);
			aggiungiProprietà(destinatario, pProposta, true);

			aggiungiProprietà(mittente, pRichiesta, true);
			aggiungiProprietà(destinatario, pRichiesta, false);
		}

		TastieraSingleton.aggiornaLog("\n~ ~ ~ ~ ~ Lo scambio si è concluso! ~ ~ ~ ~ ~");
	}

	/**
	 * Questo metodo lancia 2 dadi, il giocatore così si sposta sul tabellone e
	 * viene attivata la casella sulla quale arriva, se i 2 dadi hanno lo stesso
	 * numero allora il giocatore può tirare nuovamente, altrimenti ha la
	 * possibilità di decidere quale azione compiere prima di passare il turno
	 * 
	 * @param g Giocatore di turno
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	public void spostamento(Giocatore g, GiocoImpl gimpl) {
		gimpl.getGioco().getTabellone().getVia().setPosizionePartenza(g.getPosizione());
		// Verifica se il giocatore è in prigione
		if (g.getInPrigione()) {
			TabelloneImpl tip = new TabelloneImpl();
			tip.attivaCasella(g, gimpl); // attiva il metodo azioni di prigione
			return;
		}

		// Lancia i dadi
		int dado1 = lancioDadi();
		int dado2 = lancioDadi();
		TastieraSingleton.aggiornaLog(String.format("\n%s ha fatto %d e %d", g.getNome(), dado1, dado2));

		// Aggiorna la posizione del giocatore
		g.setPosizione((g.getPosizione() + dado1 + dado2) % gimpl.getGioco().getTabellone().getCorrispondenza().size());
		gimpl.getGioco().getTabellone().getVia().setPosizioneArrivo(g.getPosizione());
		// Verifica se il giocatore ha passato il Via
		ViaImpl vi = new ViaImpl();
		vi.azioni(g, gimpl);

		// Attiva la casella su cui il giocatore è arrivato
		TabelloneImpl ti = new TabelloneImpl();
		ti.attivaCasella(g, gimpl);

		// Se il giocatore è stato eliminato, interrompe il turno
		if (!gimpl.getGioco().getGiocatori().contains(g)) {
			return;
		}
		
		// Controlla se il giocatore è in prigione
        if (!g.getInPrigione() ) {
    		// Controlla se il giocatore può rilanciare i dadi (se ha fatto un doppio) e se
    		// non è in bancarotta
    		if (controllaDadi(dado1, dado2) && gimpl.getGioco().getGiocatori().contains(g)) {
    			System.out.println(String.format("\n%s lancia nuovamente i dadi", g.getNome()));
    			spostamento(g, gimpl); // Rilancia i dadi
    		} else {
    			// Chiamata a mosseTurno solo se non ha già eseguito le mosse
    			getUmanoVirtualeImpl(g).mosseTurno(g, gimpl);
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
	public <T extends CaselleProprietà> void conseguenzaAcquistoProprietà(Giocatore g, T proprietà, GiocoImpl gimpl) {
		if (!g.getIsVirtuale()) {
			System.out.println("\n1: Paga, 2: Abbandona");
			int scelta = TastieraSingleton.prendiInput(1, 2); // Metodo che legge l'input del giocatore
			if (scelta == 1) {
				// Il metodo paga gestisce il pagamento e la vendita di proprietà se necessario
				try {
					paga(g, proprietà.getPrezzoAcquisto(), gimpl, true);
				} catch (SoldiInsufficientiException e) {
					return;
				}
			} else if (scelta == 2) {
				TastieraSingleton
						.aggiornaLog(String.format("\nIl giocatore %s ha rinunciato e ha perso.", g.getNome()));
				bancarotta(gimpl, g);
				return; // Termina l'esecuzione dopo la bancarotta
			}
		} else {
			try {
				paga(g, proprietà.getPrezzoAcquisto(), gimpl, true);
			} catch (SoldiInsufficientiException e) {}
		}
		if (!gimpl.getGioco().getGiocatori().contains(g)) {
			// Contrassegna la proprietà come acquistabile
			proprietà.setAcquistabile(true);
			// Rimuove la proprietà dalla collezione del giocatore
			aggiungiProprietà(g, proprietà, false);
			return;
		}

		// Contrassegna la proprietà come non più acquistabile
		proprietà.setAcquistabile(false);
		// Aggiunge la proprietà alla collezione del giocatore
		aggiungiProprietà(g, proprietà, true);

	}

	public <T extends CaselleProprietà> void aggiungiProprietà(Giocatore g, T proprietà, boolean aggiungi) {
		CaselleProprietàService impl = null;
		
		if (CaselleProprietàImpl.getTipoProprietà(proprietà).equals(ListaCaselleProprietà.PROPRIETà)) {
			if (aggiungi) {
	            g.getMyProprietà().add((Proprietà) proprietà);
	         // Ordina le proprietà dopo averle aggiunte alla lista del giocatore
	            g.getMyProprietà().sort(Comparator.comparingInt(Proprietà::getNumero));
			} else {
				g.getMyProprietà().remove((Proprietà) proprietà);
			}
			impl = new ProprietàImpl();
		} else if (CaselleProprietàImpl.getTipoProprietà(proprietà).equals(ListaCaselleProprietà.STAZIONE)) {
			if (aggiungi) {
				g.getMyStazioni().add((Stazioni) proprietà);
			}
			else {
				g.getMyStazioni().remove((Stazioni) proprietà);
			}
			impl = new StazioniImpl();
		} else { // if
					// (CaselleProprietàImpl.getTipoProprietà(proprietà).equals(ListaCaselleProprietà.SERVIZI))
					// {
			if (aggiungi) {
				g.getMyServizi().add((Servizi) proprietà);
			}
			else {
				g.getMyServizi().remove((Servizi) proprietà);
			}
			impl = new ServiziImpl();
		}
		TastieraSingleton.aggiornaLog((aggiungi) ? String.format("\n%s ora possiede %s", g.getNome(), proprietà.getNome()) : String.format("%s non possiede più %s", g.getNome(), proprietà.getNome()));
		impl.aggiornaPrezzo(g, proprietà);
	}

	/**
	 * 
	 * @param g
	 * @return
	 */
	public static GiocatoreService getUmanoVirtualeImpl(Giocatore g) {
		return (g.getIsVirtuale()) ? new VirtualeImpl() : new UmanoImpl();
	}

	// Dado

	/**
	 * Questo metodo lancia un dado
	 */
	@Override
	public int lancioDadi() {
		Random dado = new Random();
		return dado.nextInt(6) + 1;
	}

	/**
	 * Questo metodo controlla se 2 dadi sono uguali (hanno lo stesso numero)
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
	 * soldi deve vendere delle proprietà (se disdire == true, pui rinunciare a pagare)
	 * 
	 * @param g
	 * @param costo
	 * @param gimpl
	 */
	@Override
	public void paga(Giocatore g, int costo, GiocoImpl gimpl, boolean disdire) throws SoldiInsufficientiException{
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			TastieraSingleton.aggiornaLog(String.format("\nIl giocatore %s ha pagato %d$ e ora ha %d$\n", g.getNome(),
					costo, g.getPortafoglio()));
		} else {
			if(disdire && !g.getIsVirtuale()) {
				System.out.println("\nNon hai abbastanza soldi per pagare."
						+ "\n0: Pago vendendo le mie proprietà"
						+ "\n1: Rinuncio");
				int n = TastieraSingleton.prendiInput(0, 1);
				if(n == 1) {
					throw new SoldiInsufficientiException(String.format("%s ha rinunciato a pagare", g.getNome()));
				} // else if(n == 0) vai avanti
			}
			TastieraSingleton.aggiornaLog(String.format(
					"\nIl giocatore %s non ha abbastanza soldi e deve ipotecare delle proprietà finché non riuscirà a pagare la tassa",
					g.getNome()));
			System.out.println(
					"(ipotecando una proprietà, questa tornerà disponibile sul tabellone e si riceverà la metà del suo prezzo originale)");
			try {
				getUmanoVirtualeImpl(g).vendiProprietà(g, costo, gimpl);
			} catch (NoProprietàException e) {
				System.out.println(e.getMessage());
				bancarotta(gimpl, g);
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
		TastieraSingleton.aggiornaLog(String.format("\nIl giocatore %s ha incassato %d$ e ora ha %d$", g.getNome(), guadagno,
				g.getPortafoglio()));
	}
}