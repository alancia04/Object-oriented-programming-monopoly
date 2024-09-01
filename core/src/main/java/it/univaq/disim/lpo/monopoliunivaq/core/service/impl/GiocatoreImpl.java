package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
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
	
	public void stampaProprietà (Giocatore g, Gioco partita) {
		if (g.getMyProprietà().isEmpty()) {
			System.out.println("Non hai proprietà");
		} else {
			System.out.println("Queste sono le tue Proprietà: ");
			for (Proprietà p : g.getMyProprietà()) {
				System.out.println(p.getNome() + " , ");
			}
		}
		if (g.getMyServizi().isEmpty()) {
			System.out.println("Non hai servizi");
		} else {
			System.out.println("Queste sono i tuoi Servizi: ");
			for (Proprietà p : g.getMyProprietà()) {
				System.out.println(p.getNome() + " , ");
			}
		}
		if (g.getMyStazioni().isEmpty()) {
			System.out.println("Non hai stazioni");
		} else {
			System.out.println("Queste sono le tue Proprietà: ");
			for (Proprietà p : g.getMyProprietà()) {
				System.out.println(p.getNome() + " , ");
			}
		}
	}
	
	/**
	 * 
	 */
	public void bancarotta(Gioco partita, Giocatore g) {
		partita.getGiocatori().remove(g);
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
		TastieraSingleton.aggiornaLog("Il giocatore " + g.getNome() + " è stato eliminato.");
	}
	
	/**
	 * 
	 * @return
	 */
	public void risoluzioneScambio(Giocatore mittente, Giocatore destinatario, int soldi, CaselleProprietà propDiScambio) {
		
	}
	
	/**
	 * Questo metodo lancia 2 dadi, il giocatore così si sposta sul tabellone e viene attivata la casella 
	 * sulla quale arriva, se i 2 dadi hanno lo stesso numero allora il giocatore può tirare nuovamente,
	 * altrimenti ha la possibilità di decidere quale azione compiere prima di passare il turno 
	 * @param gGiocatore di turno
	 * @param tImplementazione del Tabellone
	 */
	public void spostamento(Giocatore g, TabelloneImpl t, Gioco partita) {
		int dado1, dado2;
		dado1 = lancioDadi();
		dado2 = lancioDadi();
		TastieraSingleton.aggiornaLog("\n"+g.getNome() + " ha fatto " + dado1 + " e " + dado2);
		g.setPosizione((g.getPosizione() + dado1 + dado2) % TabelloneSingleton.getIstanza().getCorrispondenza().size());
		t.attivaCasella(g, t, partita);
		if (!partita.getGiocatori().contains(g)) return;
		if (controllaDadi(dado1, dado2)) {
			System.out.println("Il giocatore " + g.getNome() + " può lanciare nuovamente i dadi");
			spostamento(g, t, partita); }
		else {
			if (g.getIsVirtuale()) {
				VirtualeImpl virtuale = new VirtualeImpl ();
				virtuale.mosseTurno(g, t, partita);
			} else {
				UmanoImpl umano = new UmanoImpl ();
				umano.mosseTurno(g, t, partita);
			}	
		}
	}
	
	/**
 * Gestisce le conseguenze dell'acquisto di una proprietà da parte di un giocatore.
 * @param g Il giocatore che sta acquistando la proprietà.
 * @param c La proprietà che il giocatore sta acquistando.
 */
public void conseguenzaAcquistoProprietà(Giocatore g, CaselleProprietà c) {
    // Verifica se la proprietà è acquistabile
    if (c.getAcquistabile()) {
        // Controlla se il giocatore ha abbastanza soldi per acquistare la proprietà
        if (controlloSoldi(g, c.getPrezzoAcquisto())) {
            // Deduce il costo dell'acquisto dal portafoglio del giocatore
            g.setPortafoglio(g.getPortafoglio() - c.getPrezzoAcquisto());
            
            // Aggiunge la proprietà alla collezione del giocatore
            if (c instanceof Proprietà) {
                g.getMyProprietà().add((Proprietà) c);
            } else if (c instanceof Servizi) {
                g.getMyServizi().add((Servizi) c);
            } else if (c instanceof Stazioni) {
                g.getMyStazioni().add((Stazioni) c);
            }
            
            // Contrassegna la proprietà come non più acquistabile
            c.setAcquistabile(false);
            
            // Stampa un messaggio di conferma
            TastieraSingleton.aggiornaLog("Il giocatore " + g.getNome() + " ha acquistato " + c.getNome() + " per " + c.getPrezzoAcquisto() + ". Il suo portafoglio ora è " + g.getPortafoglio() + ".");
        } else {
            // Il giocatore non ha abbastanza soldi per acquistare la proprietà
            System.out.println("Il giocatore " + g.getNome() + " non ha abbastanza soldi per acquistare " + c.getNome() + ".");
        }
    } else {
        // La proprietà non è acquistabile (già posseduta o non in vendita)
        System.out.println("La proprietà " + c.getNome() + " non è acquistabile.");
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
	public void paga(Giocatore g, int costo, Gioco partita) {
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			TastieraSingleton.aggiornaLog("Il giocatore " + g.getNome() + " ha pagato " + costo + " e ora ha " + g.getPortafoglio());
		} else {
			System.out.println("Il giocatore " + g.getNome() + " non ha abbastanza soldi e deve ipotecare delle proprietà");
			if (g.getIsVirtuale()) {
				VirtualeImpl virtuale = new VirtualeImpl ();
				virtuale.vendiProprietà(g, costo, partita);
			} else {
				UmanoImpl umano = new UmanoImpl ();
				umano.vendiProprietà(g, costo, partita);
			}
		}
	}
	
	/**
	 *  Questo metodo permette ad un giocatore di incassare soldi
	 */
	@Override
	public void incassa(Giocatore g, int guadagno) {
		g.setPortafoglio(g.getPortafoglio() + guadagno);
		System.out.println("Il giocatore " + g.getNome() + " ha incassato " + guadagno + " e ora ha " + g.getPortafoglio());
	}

}