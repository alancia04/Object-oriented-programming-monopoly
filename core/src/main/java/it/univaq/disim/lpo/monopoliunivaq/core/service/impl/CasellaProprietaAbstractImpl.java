package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Classe di implementazione per la gestione delle caselle Proprietà.
 * <p>
 * Questa classe fornisce un metodo per determinare il tipo di casella Proprietà
 * in base al nome della casella.
 * </p>
 * 
 * @param <T> Tipo generico che estende {@link Casella}.
 */
public abstract class CasellaProprietaAbstractImpl<T extends Casella> implements CasellaService<T> {
	
	/**
     * Esegue l'azione principale della {@link CasellaProprieta}, che si attiva appena un
     * giocatore la raggiunge.
     * <p>
     * Se la proprietà è libera, il giocatore può acquistarla, se è già in possesso
     * di qualcuno, il giocatore che ci è finito sopra deve pagare l'affitto
     * corrispondente al giocatore che la possiede.
     * Se la casella raggiunta è un {@link Servizio}, il giocatore deve lanciare un dado: l'affitto
     * sarà pari al risultato del lancio x il moltiplicatore del servizio specifico. 
     * </p>
     * 
     * @param casella La casella sulla quale il giocatore si è fermato.
     * @param g       Il giocatore che è arrivato sulla casella.
     * @param gioco   L'istanza corrente del gioco.
     * 
     */
	@Override
	public void azioni(T casella, Giocatore g, Gioco gioco) {
		TabelloneImpl ti = new TabelloneImpl();
		CasellaProprieta casellaProp = (CasellaProprieta) casella;
		String tipo = null;
		if(CasellaProprietaAbstractImpl.getTipoProprieta(casellaProp).equals(ListaCaselleProprieta.PROPRIETA))
			tipo = ListaCaselleProprieta.PROPRIETA.toString().toLowerCase();
		else if(CasellaProprietaAbstractImpl.getTipoProprieta(casellaProp).equals(ListaCaselleProprieta.CONSOLE))
			tipo = ListaCaselleProprieta.CONSOLE.toString().toLowerCase();
		else // if(CaselleProprietàImpl.getTipoProprietà(casellaProp).equals(ListaCaselleProprietà.ABBONAMENTO))
			tipo = ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase();
		
		TerminaleSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), casellaProp));
		TerminaleSingleton.shortSleep();
		GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		
		if (casellaProp.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println(String.format("\nVuoi comprare %s? (Hai %d$)\n0: Sì \n1: No", (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo, g.getPortafoglio()));
				int scelta = TerminaleSingleton.prendiInput(0, 1);

				if (scelta == 0) {
					gi.conseguenzaAcquistoProprieta(g, casellaProp, gioco);
				} else { // if(scelta == 1)
					TerminaleSingleton.aggiornaLog(String.format("\n%s non ha acquistato %s", g.getNome(), (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo));
					TerminaleSingleton.longSleep();
				}
			} else {
				// Gestione per giocatore virtuale
				// Se il giocatore virtuale ha abbastanza soldi, acquista
				if (gi.controlloSoldi(g, casellaProp.getPrezzoAcquisto() + 100)) {
					gi.conseguenzaAcquistoProprieta(g, casellaProp, gioco);
				} else {
					TerminaleSingleton.aggiornaLog(String.format("\n%s non ha acquistato %s", g.getNome(), (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo));
					TerminaleSingleton.shortSleep();
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la CasellaProprietà
			Giocatore proprietario = trovaProprietario(casellaProp, gioco);
			if (!proprietario.equals(g)) {	
				int affitto = 0;
				
				if(tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase())) {
					TerminaleSingleton.aggiornaLog(
							String.format("\nL'abbonamento è posseduto da %s: %s deve pagare un affitto di %d$ x dado",
									proprietario.getNome(), g.getNome(), casellaProp.getPrezzoPagamento()));
					TerminaleSingleton.longSleep();
					int molt = ti.lancioDadi();
					System.out.println(String.format("\n%s ha tirato il dado ed è uscito %d: l'affitto è di %d$",
						g.getNome(), molt, molt * casellaProp.getPrezzoPagamento()));
					TerminaleSingleton.shortSleep();
					affitto = molt * casellaProp.getPrezzoPagamento();
				}
				else {
					TerminaleSingleton.aggiornaLog(
							String.format("\n%s è posseduta da %s: %s deve pagare un affitto di %d$",
									(tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "L'" : "La ") + tipo, proprietario.getNome(), g.getNome(), casellaProp.getPrezzoPagamento()));
					TerminaleSingleton.longSleep();
					affitto = casellaProp.getPrezzoPagamento();
				}
				
				try {
					gi.paga(g, affitto, false, gioco);
				} catch (SoldiInsufficientiException e) {
				}
				// Controlla che sia il proprietario che l'ospite non stiano in bancarotta
				if (gioco.getGiocatori().contains(proprietario)
						&& gioco.getGiocatori().contains(g)) {
					gi.incassa(proprietario, affitto);
				}
			} else {
				System.out.println(String.format("\n%s è già in tuo possesso", (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "L'" : "La ") + tipo));
				TerminaleSingleton.longSleep();
			}
		}
	}

	/**
	 * Restituisce il tipo di casella Proprietà in base alla classe della casella.
	 * <p>
	 * 
	 * @param cp  Una casella proprietà.
	 * @param <E> Il tipo generico che estende {@link CasellaProprieta}.
	 * @return Il tipo di casella Proprietà corrispondente ai valori di
	 *         {@link ListaCaselleProprieta}.
	 */
	public static <E extends CasellaProprieta> ListaCaselleProprieta getTipoProprieta(E cp) {		
		if(cp.getClass() == Proprieta.class)
			return ListaCaselleProprieta.PROPRIETA;
		if(cp.getClass() == Stazione.class)
			return ListaCaselleProprieta.CONSOLE;
		if(cp.getClass() == Servizio.class)
			return ListaCaselleProprieta.ABBONAMENTO;
		return null;
	}
	
	/**
	 * Permette di risalire al proprietario di una proprietà ritornandolo
	 * 
	 * @param proprietà	La proprietà della quale si cerca il proprietario.
	 * @param gioco		L'istanza del gioco corrente.
	 * @param <E>       Il tipo generico che estende {@link CasellaProprieta}.
	 * @return Il giocatore proprietario della proprietà.
	 */
	public <E extends CasellaProprieta> Giocatore trovaProprietario(E proprietà, Gioco gioco) {
		for (Giocatore giocatore :gioco.getGiocatori()) {
			if (giocatore.getMyCaselle().contains(proprietà)) {
				return giocatore; // Restituisce il proprietario della proprietà
			}
		}
		return null; // Se nessun giocatore possiede la proprietà
	}

}
