package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.Random;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Dado;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Operazioni;

// Sarebbe da fare astratto ma dipende da come lo fa andrea,
// in caso è da cambiare ordinaGiocatori in GiocoImpl
public class GiocatoreImpl implements Dado, Operazioni{	

	/**
	 * 
	 * @param a
	 */
	public void aggiungiCase(int a) {
		
	}
	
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
	
	/**
	 * 
	 */
	public void bancarotta() {		//vedere bene come prendere i parametri in gioco
		
	}
	
	/**
	 * 
	 * @return
	 */
	public Giocatore risoluzioneScambio() {
		return null;
	}
	
	/**
	 * Questo metodo lancia 2 dadi, il giocatore così si sposta sul tabellone e viene attivata la casella 
	 * sulla quale arriva, se i 2 dadi hanno lo stesso numero allora il giocatore può tirare nuovamente,
	 * altrimenti ha la possibilità di decidere quale azione compiere prima di passare il turno 
	 * @param gGiocatore di turno
	 * @param tImplementazione del Tabellone
	 */
	public void spostamento(Giocatore g, TabelloneImpl t) {
		int dado1, dado2;
		dado1 = lancioDadi();
		dado2 = lancioDadi();
		System.out.println(g.getNome() + " ha fatto " + dado1 + " e " + dado2);
		g.setPosizione((g.getPosizione() + dado1 + dado2) % TabelloneSingleton.getIstanza().getCorrispondenza().size());
		t.attivaCasella(g, t);
		if (controllaDadi(dado1, dado2)) {
			System.out.println("Il giocatore " + g.getNome() + "può lanciare nuovamente i dadi");
			spostamento(g, t); }
		else {
			if (g.getIsVirtuale()) {
				VirtualeImpl virtuale = new VirtualeImpl ();
				virtuale.mosseTurno(g, t);
			} else {
				UmanoImpl umano = new UmanoImpl ();
				umano.mosseTurno(g, t);
			}	
		}
	}
	
	/**
	 * 
	 * @param g
	 * @param c
	 */
	public void conseguenzaAcquistoProprietà(Giocatore g, CaselleProprietà c) {	//Con generics???
	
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
	 *Questo metodo permette ad un giocatore di pagare se ha abbastanza soldi, altrimenti deve 
	 *vendere delle proprietà
	 */
	@Override
	public void paga(Giocatore g, int costo) {
		if (controlloSoldi(g, costo)) {
			g.setPortafoglio(g.getPortafoglio() - costo);
			System.out.println("Il giocatore " + g.getNome() + " ha pagato " + costo + " e ora ha " + g.getPortafoglio());
		} else {
			System.out.println("Il giocatore " + g.getNome() + " non ha abbastanza soldi e deve ipotecare delle proprietà");
			if (g.getIsVirtuale()) {
				VirtualeImpl virtuale = new VirtualeImpl ();
				virtuale.vendiProprietà(g, costo);
			} else {
				UmanoImpl umano = new UmanoImpl ();
				umano.vendiProprietà(g, costo);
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