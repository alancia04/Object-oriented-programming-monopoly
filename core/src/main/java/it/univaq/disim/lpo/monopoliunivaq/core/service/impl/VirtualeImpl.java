package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CasellaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Scambio;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione della classe "VirtualeImpl", che estende la classe astratta {@link GiocatoreAbstractImpl}.
 * <p>
 * Questa classe rappresenta un giocatore virtuale che esegue mosse in base alla situazione della partita.
 * </p>
 * 
 */

public class VirtualeImpl extends GiocatoreAbstractImpl {

	/**
	 * Questo metodo permette ad un giocatore virtuale di decidere cosa fare dopo
	 * aver lanciato i dadi e aver interagito con le caselle. 
	 * <p>
	 * Il giocatore virtuale può scegliere di costruire case su proprietà se: 
	 * 1. Possiede tutte le proprietà di una terzina 
	 * 2. Ha abbastanza soldi in più rispetto al costo della casa. 
	 * </p>
	 * <p>
	 * Se il giocatore virtuale non possiede tutte le proprietà di una terzina o non
	 * ha abbastanza denaro per costruire case, il metodo tenta di proporre uno
	 * scambio.
	 * </p>
	 * 
	 * @param g     Giocatore virtuale che sta eseguendo il turno.
	 * @param gioco	L'istanza del gioco corrente.
	 */
	@Override
	public void mosseTurno(Giocatore g, Gioco gioco) {
		ProprietaImpl pI = new ProprietaImpl();
		// Filtra le proprietà del giocatore per trovar quelle che appartengono
		// a terzine (gruppi di proprietà dello stesso colore)
		// e rimuove dalla lista le proprietà con 4 case
		List<Proprieta> terzine = getMyProprieta(g).stream().filter(p -> pI.controllaGruppo(g, p))
				.collect(Collectors.toList());
		terzine.removeIf(p -> p.getNumCase() == 4);

		try {
			// Controlla se conviene proprone uno scambio agli altri giocatori
			propostaScambio(g, gioco);
		} catch (NoProprietaException e) {
		}

		GiocoImpl gimpl = new GiocoImpl();
		// Se il portafoglio lo permette e terzine non rimane vuota vendendole per
		// pagare
		while (controlloSoldi(g, 250) && !terzine.isEmpty()) {
			try {
				pI.costruisciCasa(g, gioco);
			} catch (NoTerzinaException | SoldiInsufficientiException e) {
				gimpl.cooldown(gioco);
				return;
			}
		}

		gimpl.cooldown(gioco);
	}

	/**
	 * Questo metodo permette ad un giocatore virtuale di vendere delle proprietà 
	 * nel caso in cui non si hanno abbastanza soldi per pagare, se non si dispone 
	 * di alcuna proprietà si va in bancarotta.
	 * Vengono vendute prima le proprietà meno utili cercando di limitare le perdite, l'ordine di vendita è:
	 * - Servizi;
	 * - Stazioni;
	 * - Proprietà singole o doppie;
	 * - Case da Proprietà con 1 casa;
	 * - Case da Proprietà con 2 casa;
	 * - Case da Proprietà con 3 casa;
	 * - Case da Proprietà con 4 casa;
	 * - Proprietà con 0 case, perdendo quindi la terzina. 
	 * 
	 * @param g		Il giocatore virtuale che vende le proprietà.
	 * @param costo	L'importo che deve pagare.
	 * @param gioco	L'istanza del gioco corrente.
	 * @throws NoProprietaException	Se il giocatore non possiede caselle Proprietà da vendere.
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException {
		UniformRandomProvider random = RandomSource.WELL_1024_A.create();
		CasellaProprieta daVendere = null;

		while (!controlloSoldi(g, costo)) {

			if (g.getMyCaselle().isEmpty()) {
				throw new NoProprietaException(String.format("\n%s non ha proprietà da vendere!", g.getNome()));

				// Vendi servizi
			} else if (!getMyServizi(g).isEmpty()) {
				daVendere = getMyServizi(g).get(random.nextInt(getMyServizi(g).size()));
				
				// Vendi stazioni
			} else if (!getMyStazioni(g).isEmpty()) {
				daVendere = getMyStazioni(g).get(random.nextInt(getMyStazioni(g).size()));

				// Vendi proprietà
			} else {
				ProprietaImpl pI = new ProprietaImpl();
				List<Proprieta> terzine = getMyProprieta(g).stream().filter(p -> pI.controllaGruppo(g, p))
						.collect(Collectors.toList());
				// Creato una nuova lista avente tutte le proprietà del giocatore, meno le
				// terzine
				List<Proprieta> nonTerzine = new ArrayList<>(getMyProprieta(g));
				nonTerzine.removeAll(terzine);
				// Lista delle proprietà con almeno 1 casa
				List<Proprieta> propConCase = getMyProprieta(g).stream().filter(p -> p.getNumCase() >= 1)
						.collect(Collectors.toList());

				// Se hai proprietà "sfuse"
				if (!nonTerzine.isEmpty()) {
					daVendere = nonTerzine.get(random.nextInt(nonTerzine.size()));

					// Hai solo terzine
					// Vendi le case delle proprietà, da quelle che ne hanno di meno
				} else if (propConCase.size() > 0) {
					Proprieta propScelta = null;

					List<Proprieta> unaCasa = getMyProprieta(g).stream().filter(p -> (p.getNumCase() == 1))
							.collect(Collectors.toList());
					List<Proprieta> dueCase = getMyProprieta(g).stream().filter(p -> (p.getNumCase() == 2))
							.collect(Collectors.toList());
					List<Proprieta> treCase = getMyProprieta(g).stream().filter(p -> (p.getNumCase() == 3))
							.collect(Collectors.toList());
					List<Proprieta> quattroCase = getMyProprieta(g).stream().filter(p -> (p.getNumCase() == 4))
							.collect(Collectors.toList());

					if (!unaCasa.isEmpty())
						propScelta = unaCasa.get(random.nextInt(unaCasa.size()));
					else if (!dueCase.isEmpty())
						propScelta = dueCase.get(random.nextInt(dueCase.size()));
					else if (!treCase.isEmpty())
						propScelta = treCase.get(random.nextInt(treCase.size()));
					else // if(!quattroCase.isEmpty())
						propScelta = quattroCase.get(random.nextInt(quattroCase.size()));

					// Completo la vendita della casa
					TerminaleSingleton.aggiornaLog(
							String.format("\n%s ha demolito una casa su %s", g.getNome(), propScelta.getNome()));
					TerminaleSingleton.shortSleep();
					propScelta.setNumCase(propScelta.getNumCase() - 1);
					pI.modificaCasa(g, propScelta);
					incassa(g, propScelta.getPrezzoCase() / 2);
					continue; // Vai al prossimo ciclo

					// Hai solo terzine senza case (perdi la terzina)
				} else {
					daVendere = terzine.get(random.nextInt(terzine.size()));
				}

			}

			// Completo la vendita di proprietà
			TerminaleSingleton.aggiornaLog(
					String.format("\n%s ha venduto %s e la proprietà è tornata disponibile sul tabellone\n",
							g.getNome(), daVendere.getNome()));
			TerminaleSingleton.shortSleep();
			incassa(g, daVendere.getPrezzoAcquisto() / 2);
			daVendere.setAcquistabile(true);
			GiocatoreServiceFactory.getGiocatoreService(g.getClass()).aggiungiProprieta(g, daVendere, false);

		}

		try {
			paga(g, costo, false, gioco);
		} catch (SoldiInsufficientiException e) {
		}

	}
	
	/**
	 * Permette ad un giocatore virtuale di proporre uno scambio cosi da 
	 * completare una terzina.
	 * Il virtuale ricerca alcune delle proprietà mancanti per completare delle terzine 
	 * da altri giocatori; se conviene , propone lo scambio al giocatore che possiede
	 * la proprietà d'interesse offrendo un prezzo appetibile. 
	 * 
	 * @param g		Il giocatore che propone lo scambio.
	 * @param gioco	L'istanza del gioco corrente.
	 * @throws NoProprietaException	Se il giocatore non possiede proprietà.
	 */
	@Override
	public void propostaScambio(Giocatore g, Gioco gioco) throws NoProprietaException {
		ProprietaImpl pi = new ProprietaImpl();
		Proprieta propCoppia = null;
		for (int i = 0; i < getMyProprieta(g).size() - 1; i++) {
			// Se ha 2 proprietà dello stesso colore (su cui non ha già una terzina),
			// ricerca una proprietà dello stesso colore
			if (getMyProprieta(g).get(i).getColore().equals(getMyProprieta(g).get(i + 1).getColore())
					&& !pi.controllaGruppo(g, getMyProprieta(g).get(i))) 
					propCoppia = getMyProprieta(g).get(i);
		}
		if(propCoppia == null)
			return;
			
		String colore = propCoppia.getColore();
		List<Giocatore> nuovaListaGiocatori = new ArrayList<>();
		nuovaListaGiocatori.addAll(gioco.getGiocatori());
		nuovaListaGiocatori.remove(g);
		for (Giocatore gScambio : nuovaListaGiocatori) {
			// Estrai il colore dalle proprietà del giocatore
		    List<String> coloriProp = getMyProprieta(gScambio).stream()
		            .map(Proprieta::getColore)  // Usa getColore() direttamente
		            .collect(Collectors.toList());

		    if (coloriProp.contains(colore)) {
		        Proprieta pRichiesta = getMyProprieta(gScambio).stream()
		                .filter(proprietà -> proprietà.getColore().equals(colore)) // Usa getColore() per il confronto
		                .collect(Collectors.toList())
		                .get(0); // Prendi la prima proprietà che corrisponde al colore
				if (getMyServizi(g).size() == 1 && (pRichiesta.getPrezzoAcquisto() - getMyServizi(g).get(0).getPrezzoAcquisto()) < 50) {
					GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
							getMyServizi(g).get(0), pRichiesta, gioco));
				} else {
					List<Proprieta> propScambiabili = getMyProprieta(g).stream()
							.filter(proprietà -> (!(proprietà.getColore().equals(colore))
									&& !(pi.controllaGruppo(g, proprietà))))
							.collect(Collectors.toList());
					if (!(propScambiabili.isEmpty())) {
						UniformRandomProvider random = RandomSource.WELL_1024_A.create();
						Proprieta pProposta = propScambiabili.get(random.nextInt(propScambiabili.size()));
						GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
								pProposta, pRichiesta, gioco));
					} else if (getMyStazioni(g).size() == 1 && (pRichiesta.getPrezzoAcquisto() - getMyStazioni(g).get(0).getPrezzoAcquisto()) < 50){
						GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
								getMyStazioni(g).get(0), pRichiesta, gioco));
					} else if (controlloSoldi(g, pRichiesta.getPrezzoAcquisto() + 120)) {
						int sProposta = pRichiesta.getPrezzoAcquisto() + 20;
						GiocatoreServiceFactory.getGiocatoreService(gScambio.getClass()).rispostaScambio(new Scambio(ModScambi.COMPRARE, g, gScambio,
								sProposta, 0, null, pRichiesta, gioco));
					}
				}
			}
		}
	}

	/**
	 * Questo metodo permette ad un giocatore virtuale di rispondere ad uno scambio che
	 * gli è stato proposto da un altro giocatore, valutando se conviene in termini di
	 * valore delle proprietà e soldi coinvolti. 
	 * 
	 * @param s	Lo scambio a cui rispondere.
	 */
	@Override
	public void rispostaScambio(Scambio s) {
		System.out.println("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~");
		TerminaleSingleton.longSleep();
		System.out.println(String.format("\nMittente: %s \nDestinatario: %s", s.getMittente().getNome(), s.getDestinatario().getNome()));
		TerminaleSingleton.shortSleep();
		System.out.println(String.format("\nProposta: %s \nRichiesta: %s\n",
				((s.getsProposta() == 0) ? s.getpProposta().getNome() : s.getsProposta() + "$"),
				((s.getsRichiesta() == 0) ? s.getpRichiesta().getNome() : s.getsRichiesta() + "$")));
		TerminaleSingleton.shortSleep();

		if (s.getMod() == ModScambi.VENDERE) { // Il virtuale compra una proprietà
			// Il virtuale accetta se massimo la proprietà la paga 70 in più del prezzo di
			// acquisto
			if ((s.getpProposta().getPrezzoAcquisto() + 70) - s.getsRichiesta() >= 0) {
				TerminaleSingleton.aggiornaLog(String.format("\n%s ha accettato lo scambio", s.getDestinatario().getNome()));
				risoluzioneScambio(new Scambio(ModScambi.COMPRARE, s.getDestinatario(), s.getMittente(), s.getsRichiesta(), 0, null, s.getpProposta(), s.getGioco()));
				return;
			}
		}

		if (s.getMod() == ModScambi.COMPRARE) { // Il virtuale vende una proprietà
			ProprietaImpl pI = new ProprietaImpl();
			// Verifica se lo scambio conviene
			if ((s.getsProposta() - (s.getpRichiesta().getPrezzoAcquisto() - 20)) >= 0) {
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CasellaProprietaAbstractImpl.getTipoProprieta(s.getpRichiesta()).equals(ListaCaselleProprieta.PROPRIETA)
						|| !pI.controllaGruppo(s.getDestinatario(), (Proprieta) s.getpRichiesta())) {
					TerminaleSingleton
							.aggiornaLog(String.format("\n%s ha accettato lo scambio", s.getDestinatario().getNome()));
					risoluzioneScambio(new Scambio(ModScambi.VENDERE, s.getDestinatario(), s.getMittente(), 0, s.getsProposta(), s.getpRichiesta(), null,
							s.getGioco()));
					return;
				}
			}
		}

		if (s.getMod() == ModScambi.SCAMBIARE) { // Scambio di proprietà
			ProprietaImpl pI = new ProprietaImpl();
			// Verifica se lo scambio conviene
			if (s.getpRichiesta().getPrezzoAcquisto() - s.getpProposta().getPrezzoAcquisto() < 80) {
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CasellaProprietaAbstractImpl.getTipoProprieta(s.getpRichiesta()).equals(ListaCaselleProprieta.PROPRIETA)
						|| !pI.controllaGruppo(s.getDestinatario(), (Proprieta) s.getpRichiesta())) {
					TerminaleSingleton
							.aggiornaLog(String.format("\n%s ha accettato lo scambio", s.getDestinatario().getNome()));
					risoluzioneScambio(new Scambio(ModScambi.SCAMBIARE, s.getMittente(), s.getDestinatario(), 0, 0, s.getpProposta(), s.getpRichiesta(), s.getGioco()));
					return;
				}
			}
		}
		TerminaleSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", s.getDestinatario().getNome()));
	}
}