package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaServizi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaStazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Classe di implementazione per la gestione delle caselle Proprietà.
 * <p>
 * Questa classe fornisce un metodo per determinare il tipo di casella Proprietà
 * in base al nome della casella.
 * </p>
 * 
 */
public class CaselleProprietaImpl implements CasellaService {
	
	@Override
	public void azioni(Giocatore g, Gioco gioco) {
		TabelloneImpl ti = new TabelloneImpl();
		CaselleProprieta casellaProp = (CaselleProprieta) ti.controllaPosizione(g, gioco);
		String tipo = null;
		// Recupera la CasellaProprietà su cui si trova il giocatore
		if(CaselleProprietaImpl.getTipoProprieta(casellaProp).equals(ListaCaselleProprieta.PROPRIETA))
			tipo = ListaCaselleProprieta.PROPRIETA.toString().toLowerCase();
		else if(CaselleProprietaImpl.getTipoProprieta(casellaProp).equals(ListaCaselleProprieta.CONSOLE))
			tipo = ListaCaselleProprieta.CONSOLE.toString().toLowerCase();
		else // if(CaselleProprietàImpl.getTipoProprietà(casellaProp).equals(ListaCaselleProprietà.SERVIZIO))
			tipo = ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase();
		
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), casellaProp));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (casellaProp.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println(String.format("\nVuoi comprare %s? (Hai %d$)\n0: Sì \n1: No", (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo, g.getPortafoglio()));
				int scelta = TastieraSingleton.prendiInput(0, 1);

				if (scelta == 0) {
					gi.conseguenzaAcquistoProprieta(g, casellaProp, gioco);
				} else { // if(scelta == 1)
					TastieraSingleton.aggiornaLog(String.format("\n%s non ha acquistato %s", g.getNome(), (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo));
				}
			} else {
				// Gestione per giocatore virtuale
				// Se il giocatore virtuale ha abbastanza soldi, acquista
				if (gi.controlloSoldi(g, casellaProp.getPrezzoAcquisto() + 100)) {
					gi.conseguenzaAcquistoProprieta(g, casellaProp, gioco);
				} else {
					TastieraSingleton.aggiornaLog(String.format("\n%s non ha acquistato %s", g.getNome(), (tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "l'" : "la ") + tipo));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la CasellaProprietà
			Giocatore proprietario = trovaProprietario(casellaProp, gioco);
			if (!proprietario.equals(g)) {	
				int affitto = 0;
				
				if(tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase())) {
					TastieraSingleton.aggiornaLog(
							String.format("\nL'abbonamento è posseduto da %s: %s deve pagare un affitto di %d$ x dado",
									proprietario.getNome(), g.getNome(), casellaProp.getPrezzoPagamento()));
					int molt = gi.lancioDadi();
					System.out.println(String.format("\n%s ha tirato il dado ed è uscito %d: l'affitto è di %d$",
						g.getNome(), molt, molt * casellaProp.getPrezzoPagamento()));
					affitto = molt * casellaProp.getPrezzoPagamento();
				}
				else {
					TastieraSingleton.aggiornaLog(
							String.format("\n%s è posseduta da %s: %s deve pagare un affitto di %d$",
									(tipo.equals(ListaCaselleProprieta.ABBONAMENTO.toString().toLowerCase()) ? "L'" : "La ") + tipo, proprietario.getNome(), g.getNome(), casellaProp.getPrezzoPagamento()));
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
			}
		}
	}

	/**
	 * Restituisce il tipo di casella Proprietà in base al nome della casella.
	 * <p>
	 * Questo metodo controlla se il nome corrisponde a una stazione, servizio o
	 * proprietà.
	 * </p>
	 * 
	 * @param nome Il nome della casella
	 * @return Il tipo di casella Proprietà corrispondente ai valori di
	 *         {@link ListaCaselleProprietà}
	 */
	public static <T extends CaselleProprieta> ListaCaselleProprieta getTipoProprieta(T cp) {		
		List<String> ls = Arrays.stream(ListaStazioni.values())
                .map(Enum::toString)
                .collect(Collectors.toList());
		if(ls.contains(cp.getNomeStringa()))
			return ListaCaselleProprieta.CONSOLE;
		
		//ls.clear();
		ls = Arrays.stream(ListaServizi.values())
                .map(Enum::toString)
                .collect(Collectors.toList());
		if(ls.contains(cp.getNomeStringa()))
			return ListaCaselleProprieta.ABBONAMENTO;
		
		// Altrimenti è una Proprietà
		return ListaCaselleProprieta.PROPRIETA;
		
		/*for (ListaStazioni ls : ListaStazioni.values())
			if (ls.toString().equals(((CaselleProprietà)cp).getNome()))
				return ListaCaselleProprietà.STAZIONE;
		for (ListaServizi ls : ListaServizi.values())
			if (ls.toString().equals(((CaselleProprietà)cp).getNome()))
				return ListaCaselleProprietà.SERVIZIO;
		// Altrimenti è una Proprietà
		return ListaCaselleProprietà.PROPRIETà;*/

	}

	public <T extends CaselleProprieta> Giocatore trovaProprietario(T proprietà, Gioco gioco) {
		for (Giocatore giocatore :gioco.getGiocatori()) {
			if (giocatore.getMyProprieta().contains(proprietà) || giocatore.getMyStazioni().contains(proprietà)
					|| giocatore.getMyServizi().contains(proprietà)) {
				return giocatore; // Restituisce il proprietario della proprietà
			}
		}
		return null; // Se nessun giocatore possiede la proprietà
	}

}
