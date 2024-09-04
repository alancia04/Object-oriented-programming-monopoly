package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Operazioni;

public class GiocatoreImpl implements Dado, Operazioni{	
	
	/**
	 * Questo metodo controlla se un giocatore ha la quantità di soldi 
	 * necessaria prima di pagare
	 * @param gGiocatore che deve pagare
	 * @param costoSoldi da pagare
	 * @return Vero se ha abbastanza soldi, Falso altrimenti
	 */
	public boolean controlloSoldi(Giocatore g, int costo) {
		return (g.getPortafoglio() >= costo);
	}
	
	public void stampaProprietà (Giocatore g) {
		if (g.getMyProprietà().isEmpty()) {
			System.out.println("Non hai proprietà");
		} else {
			System.out.println("Queste sono le tue Proprietà: \n");
			for (Proprietà p : g.getMyProprietà()) {
				System.out.println(p.getNome() + " , ");
			}
		}
		if (g.getMyServizi().isEmpty()) {
			System.out.println("Non hai servizi");
		} else {
			System.out.println("Queste sono i tuoi Servizi: ");
			for (Servizi p : g.getMyServizi()) {
				System.out.println(p.getNome() + " , ");
			}
		}
		if (g.getMyStazioni().isEmpty()) {
			System.out.println("Non hai stazioni");
		} else {
			System.out.println("Queste sono le tue Stazioni: ");
			for (Stazioni p : g.getMyStazioni()) {
				System.out.println(p.getNome() + " , ");
			}
		}
	}
	
	/**
	 * 
	 */
	public void bancarotta(GiocoImpl gimpl, Giocatore g) {
		gimpl.getGioco().getGiocatori().remove(g);
		for ( Proprietà p : g.getMyProprietà()) {
			p.setAcquistabile(true);
			p.setNumCase(0);
		}
		for ( Servizi s : g.getMyServizi()) {
			s.setAcquistabile(true);
		}
		for ( Stazioni s : g.getMyStazioni()) {
			s.setAcquistabile(true);
		}
		TastieraSingleton.aggiornaLog(String.format("Il giocatore %s è stato eliminato", g.getNome()));
	}
	
	/**
	 * 
	 * @return
	 */
	public void risoluzioneScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl) {

		if (mod == ModScambi.VENDERE) {
			// mittente cede pProposta, incassa sRichiesta
			// destinatario prende pProposta, paga sRichiesta
			incassa(mittente, sRichiesta);
			paga(destinatario, sRichiesta, gimpl);

			scambioProprietà(mittente, destinatario, pProposta);
		} else if (mod == ModScambi.COMPRARE) {
			// mittente prende pRichiesta, paga sProposta
			// destinatario cede pRichiesta, incassa sProposta
			incassa(destinatario, sProposta);
			paga(mittente, sProposta, gimpl);

			scambioProprietà(destinatario, mittente, pRichiesta);
		} else if (mod == ModScambi.SCAMBIARE) {
			// mittente cede pProposta, prende pRichiesta
			// destinatario prende pProposta, cede pRichiesta
			scambioProprietà(mittente, destinatario, pProposta);
			scambioProprietà(destinatario, mittente, pRichiesta);
		}

		TastieraSingleton.aggiornaLog("\n~ ~ ~ ~ ~ Lo scambio si è concluso! ~ ~ ~ ~ ~");
	}
	
	/**
	 * Questo metodo lancia 2 dadi, il giocatore così si sposta sul tabellone e viene attivata la casella 
	 * sulla quale arriva, se i 2 dadi hanno lo stesso numero allora il giocatore può tirare nuovamente,
	 * altrimenti ha la possibilità di decidere quale azione compiere prima di passare il turno 
	 * @param gGiocatore di turno
	 * @param tImplementazione del Tabellone
	 */
	public void spostamento(Giocatore g, TabelloneImpl t, GiocoImpl gimpl) {
		TabelloneSingleton.getIstanza().getVia().setPosizionePartenza(g.getPosizione());
		int dado1, dado2;
		dado1 = lancioDadi();
		dado2 = lancioDadi();
		TastieraSingleton.aggiornaLog(String.format("\n%s ha fatto %d e %d", g.getNome(), dado1, dado2));
		g.setPosizione((g.getPosizione() + dado1 + dado2) % TabelloneSingleton.getIstanza().getCorrispondenza().size());
		TabelloneSingleton.getIstanza().getVia().setPosizioneArrivo(g.getPosizione());
		// Controlla se il giocatore ha passato il Via dopo essersi mosso
		t.getMappaImpl().get(0).azioni(g, t, gimpl);
		
		t.attivaCasella(g, t, gimpl);
		// Se con l'ultimo spostamento il giocatore è stato eliminato, non continua il turno
		if (!gimpl.getGioco().getGiocatori().contains(g))
			return;
		if (controllaDadi(dado1, dado2)) {
			System.out.println(String.format("Il giocatore %s può lanciare nuovamente i dadi", g.getNome()));
			spostamento(g, t, gimpl);
		} else {
			getUmanoVirtualeImpl(g).mosseTurno(g, t, gimpl);
		}
	}

	
	/**
     * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un giocatore
     */
	public <T extends CaselleProprietà> void conseguenzaAcquistoProprietà(Giocatore g, T c, GiocoImpl gimpl)  {
		
        // DA RISCRIVERE CON IL METODO DI AGGIUNTA PROPRIETà
		// Il metodo paga gestisce il pagamento e la vendita di proprietà se necessario
	        paga(g, c.getPrezzoAcquisto(), gimpl);
	        	
	            // Aggiunge la proprietà alla collezione del giocatore
	            if (c instanceof Proprietà) {
	                g.getMyProprietà().add((Proprietà) c);
	            } else if (c instanceof Stazioni) {
	                g.getMyStazioni().add((Stazioni) c);
	            } else if (c instanceof Servizi) {
	                g.getMyServizi().add((Servizi) c);
	            }
	            
	            // Contrassegna la proprietà come non più acquistabile
	            c.setAcquistabile(false);
	}
	
	
	// Dado
	
	/**
	 * Questo metodo lancia un dado
	 */
	@Override
	public int lancioDadi() {
		Random dado=new Random();
		return dado.nextInt(6)+1;
	}
	
	/**
	 * Questo metodo controlla se 2 dadi sono uguali (hanno lo stesso numero)
	 */
	@Override
	public boolean controllaDadi(int dado1, int dado2) {
		return (dado1 == dado2);
	}
	
	
	// Operazioni
	
	/**
	 *Questo metodo permette ad un giocatore di pagare, ma se non ha abbastanza soldi deve vendere
	 * delle proprietà
	 */
	@Override
	public void paga(Giocatore g, int costo, GiocoImpl gimpl) {
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			TastieraSingleton.aggiornaLog(String.format("Il giocatore %s ha pagato %d e ora ha %d$", g.getNome(), costo, g.getPortafoglio()));
		} else {
			System.out.println(String.format("Il giocatore %s non ha abbastanza soldi e deve ipotecare delle propreità finché non riuscirà a pagare la tassa \\n(ipotecando una proprietà, questa tornerà disponibile sul tabellone e si riceverà la metà del suo prezzo originale)", g.getNome()));
			try {
				getUmanoVirtualeImpl(g).vendiProprietà(g, costo, gimpl);
			}
			catch(NoProprietàException e) {
				System.out.println(e.getMessage());
				bancarotta(gimpl, g);
			}
		}
	}

	
	/**
	 *  Questo metodo permette ad un giocatore di incassare soldi
	 */
	@Override
	public void incassa(Giocatore g, int guadagno) {
		g.setPortafoglio(g.getPortafoglio() + guadagno);
		System.out.println(String.format("Il giocatore %s ha incassato %d e ora ha %d", g.getNome(), guadagno, g.getPortafoglio()));
	}
	
	
	public static GiocatoreService getUmanoVirtualeImpl(Giocatore g) {
		return (g.getIsVirtuale()) ? new VirtualeImpl() : new UmanoImpl();
	}

	public static void scambioProprietà(Giocatore proprietario, Giocatore destinatario, CaselleProprietà p) {
		if (proprietario.getMyProprietà().contains(p)) {
			proprietario.getMyProprietà().remove(p);
			destinatario.getMyProprietà().add((Proprietà) p); // Non penso si possa fare a meno del cast
		} else if (proprietario.getMyStazioni().contains(p)) {
			proprietario.getMyStazioni().remove(p);
			destinatario.getMyStazioni().add((Stazioni) p); // Non penso si possa fare a meno del cast
		} else if (proprietario.getMyServizi().contains(p)) {
			proprietario.getMyServizi().remove(p);
			destinatario.getMyServizi().add((Servizi) p); // Non penso si possa fare a meno del cast
		}
	}


}