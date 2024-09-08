package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Comparator;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Operazioni;

public class GiocatoreImpl implements Dado, Operazioni{	
	
	/**
	 * Questo metodo controlla se un giocatore ha la quantità di soldi 
	 * necessaria prima di pagare
	 * @param g Giocatore che deve pagare
	 * @param costo Soldi da pagare
	 * @return Vero se ha abbastanza soldi, Falso altrimenti
	 */
	public boolean controlloSoldi(Giocatore g, int costo) {
		return (g.getPortafoglio() >= costo);
	}
	
	/**
	 * Questo metodo stampa le Proprietà di un giocatore
	 * @param g Giocatore del quale verranno stampate le proprietà
	 */
	public void stampaProprietà (Giocatore g) {
		if (g.getMyProprietà().isEmpty()) {
			System.out.println("Non hai proprietà");
		} else {
			System.out.println("Queste sono le tue Proprietà:");
	        g.getMyProprietà().stream()
            .sorted(Comparator.comparingInt(Proprietà::getNumero))
            .forEach(p -> System.out.println(p.getNome() + " , "));
		}
		if (g.getMyServizi().isEmpty()) {
			System.out.println("Non hai servizi");
		} else {
			System.out.println("Queste sono i tuoi Servizi:");
	        g.getMyServizi().stream()
            .forEach(s -> System.out.println(s.getNome() + " , "));
		}
		if (g.getMyStazioni().isEmpty()) {
			System.out.println("Non hai stazioni");
		} else {
			System.out.println("Queste sono le tue Stazioni:");
	        g.getMyStazioni().stream()
            .forEach(st -> System.out.println(st.getNome() + " , "));}
		}
	
	/**
	 * Questo metodo manda in bancarotta un giocatore eliminandolo dalla lista di giocatori
	 * e facendo tornare acquistabili le sue proprietà
	 * @param gimpl
	 * @param g
	 */
	public void bancarotta(GiocoImpl gimpl, Giocatore g) { 
	    // Passa il turno prima di rimuovere il giocatore
	    gimpl.passaggioTurno(g);
	    g.setPosizione(-1);
	    gimpl.getGioco().getGiocatori().remove(g);
		g.getMyProprietà().forEach(p -> {
	        p.setAcquistabile(true);
	        p.setNumCase(0);    
	        });
		
		// Verifica se tutte le proprietà sono acquistabili
	    boolean tutteAcquistabili = g.getMyProprietà().stream().allMatch(p -> p.getAcquistabile());
	    if (tutteAcquistabili) {
	        System.out.println("\u001b[1m\u001b[38;5;196mPROPRIETÀ INSERITE COME ACQUISTABILI\u001B[0m");
	    }
		 // Dimostra che la proprietà rimane nella lista del giocatore
		 // CONTROLLARE
		 if (!g.getMyProprietà().isEmpty() || !g.getMyServizi().isEmpty() || !g.getMyStazioni().isEmpty())
			 System.out.println("\u001b[1m\u001b[38;5;196mLA LISTA DEL GIOCATORE NON È VUOTA\u001B[0m");
		 
	    g.getMyServizi().forEach(s -> s.setAcquistabile(true));
	    g.getMyStazioni().forEach(st -> st.setAcquistabile(true));
		TastieraSingleton.aggiornaLog(String.format("Il giocatore %s è stato eliminato", g.getNome()));
	}
	
	/**
	 * Questo metodo permette di concludere lo scambio tra 2 giocatori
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
	public void spostamento(Giocatore g, GiocoImpl gimpl) {
		gimpl.getGioco().getTabellone().getVia().setPosizionePartenza(g.getPosizione());

	    // Verifica se il giocatore è in prigione
	    if (g.getInPrigione()) {
	    	TabelloneImpl tip = new TabelloneImpl();
	    	tip.attivaCasella(g, gimpl);
	        // Se è in prigione, esegue solo le mosse ma non si sposta
	        getUmanoVirtualeImpl(g).mosseTurno(g, gimpl);
	        return; // Interrompe l'esecuzione del metodo se il giocatore è in prigione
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

	    // Controlla se il giocatore può rilanciare i dadi (se ha fatto un doppio) e che non sia in prigione per rilanciare
	    if (controllaDadi(dado1, dado2) && !g.getInPrigione()) { 
	            System.out.println(String.format("\n%s lancia nuovamente i dadi", g.getNome()));
	            spostamento(g, gimpl); // Rilancia i dadi
	    } else {
	        // Chiamata a mosseTurno solo se non ha già eseguito le mosse
	        getUmanoVirtualeImpl(g).mosseTurno(g, gimpl);
	    }
	}
	/**
	 * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un giocatore
	 * aggiungendola alla sua lista di proprietà e rendendola non più acquistabile
	 * @param <T>
	 * @param g
	 * @param c
	 * @param gimpl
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
	
	/**
	 * 
	 * @param g
	 * @return
	 */
	public static GiocatoreService getUmanoVirtualeImpl(Giocatore g) {
		return (g.getIsVirtuale()) ? new VirtualeImpl() : new UmanoImpl();
	}

	/**
	 * Questo metodo permette lo scambio di proprietà tra 2 giocatori
	 * @param proprietario
	 * @param destinatario
	 * @param p
	 */
	public static void scambioProprietà(Giocatore proprietario, Giocatore destinatario, CaselleProprietà p) {
		if (proprietario.getMyProprietà().removeIf(prop -> prop.equals(p))) {
	        destinatario.getMyProprietà().add((Proprietà) p);
	    } else if (proprietario.getMyStazioni().removeIf(st -> st.equals(p))) {
	        destinatario.getMyStazioni().add((Stazioni) p);
	    } else if (proprietario.getMyServizi().removeIf(serv -> serv.equals(p))) {
	        destinatario.getMyServizi().add((Servizi) p);
	    }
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
			TastieraSingleton.aggiornaLog(String.format("\nIl giocatore %s ha pagato %d$ e ora ha %d$\n", g.getNome(), costo, g.getPortafoglio()));
		} else {
			System.out.println(String.format("\nIl giocatore %s non ha abbastanza soldi e deve ipotecare delle proprietà finché non riuscirà a pagare la tassa", g.getNome()));
			if (!g.getIsVirtuale()) {
				System.out.println("(ipotecando una proprietà, questa tornerà disponibile sul tabellone e si riceverà la metà del suo prezzo originale)");
	        	System.out.println("1. Vendi proprietà\n2. Rinuncia e perdi");      
		        int scelta = TastieraSingleton.prendiInput(1, 2); // Metodo che legge l'input del giocatore
		        if (scelta == 1) {
		            try {
		                getUmanoVirtualeImpl(g).vendiProprietà(g, costo, gimpl);
		            } catch (NoProprietàException e) {
		                System.out.println(e.getMessage());
		                bancarotta(gimpl, g);
		            }
		        } else if (scelta == 2) {
		            bancarotta(gimpl, g);
		            System.out.println(String.format("\nIl giocatore %s ha rinunciato e ha perso.", g.getNome()));
		        }
	        } else {
	        	try {
					getUmanoVirtualeImpl(g).vendiProprietà(g, costo, gimpl);
				}
				catch(NoProprietàException e) {
					System.out.println(e.getMessage());
					bancarotta(gimpl, g);
				}
			}
	    }
	}

	/**
	 *  Questo metodo permette ad un giocatore di incassare soldi
	 */
	@Override
	public void incassa(Giocatore g, int guadagno) {
		g.setPortafoglio(g.getPortafoglio() + guadagno);
		System.out.println(String.format("\nIl giocatore %s ha incassato %d$ e ora ha %d$", g.getNome(), guadagno, g.getPortafoglio()));
	}
}