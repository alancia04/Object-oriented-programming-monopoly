package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Imprevisto;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaImprevisti;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

/**
 * Implementazione del servizio per le carte di tipo "Imprevisto" nel gioco MonopoliUnivaq.
 * <p>
 * Questa classe gestisce l'estrazione di una carta Imprevisto casuale e la sua esecuzione.
 * </p>
 * 
 */
public class ImprevistoImpl implements CasellaService<Imprevisto> {

	/**
	 * Variabile per la pescata casuale di una carta Imprevisto.
	 */
	private UniformRandomProvider cartaPescata;

	/**
	 * Costruttore della classe Inizializza l'oggetto Random per pescare le carte.
	 */
	public ImprevistoImpl() {
		cartaPescata = RandomSource.WELL_1024_A.create();
	}

	/**
	 * Pesca una carta casuale dal mazzo degli Imprevisti (la Enum {@link ListaImprevisti}) e la esegue.
	 * 
	 * @param imp 	L'istanza della classe.
	 * @param g     Il giocatore che pesca la carta Imprevisto.
	 * @param gioco L'istanza del gioco corrente.
	 */
	@Override
	public void azioni(Imprevisto imp, Giocatore g, Gioco gioco) {
		TabelloneSingleton tab = gioco.getTabellone();
		TabelloneImpl ti = new TabelloneImpl();
		
		TerminaleSingleton.aggiornaLog(String.format("\n%s è finito su un Imprevisto!", g.getNome()));
		TerminaleSingleton.aggiornaLog(String.format("\nLa carta pescata è: "));

		// Pesca una carta imprevisto casuale
		int n = cartaPescata.nextInt(ListaImprevisti.values().length);
		ListaImprevisti imprevisto = ListaImprevisti.values()[n];
		GiocatoreService gI = GiocatoreServiceFactory.getGiocatoreService(g.getClass());
		
		switch (imprevisto) {
		
		case VAIINPRIGIONE: {
			TerminaleSingleton.aggiornaLog("Avanza fino alla Prigione più vicina. ");
			TerminaleSingleton.longSleep();
			while (!(tab.getCorrispondenza().get(g.getPosizione()).getNome().equals(tab.getPrigioni().getNome())))
				g.setPosizione((g.getPosizione() + 1) % tab.getCorrispondenza().size());
			TerminaleSingleton.aggiornaLog(ti.stampaTabellone(gioco));
			TerminaleSingleton.longSleep();
			ti.attivaCasella(g, gioco);
			break;
		}
		case AVANTI3: {
			TerminaleSingleton.aggiornaLog("Vai avanti di 3 caselle. ");
			TerminaleSingleton.longSleep();
			// Verifica se ha superato il Via
			Via via = tab.getVia();
			via.setPosizionePartenza(g.getPosizione());
			g.setPosizione((g.getPosizione() + 3) % tab.getCorrispondenza().size());
			via.setPosizioneArrivo(g.getPosizione());
			TerminaleSingleton.aggiornaLog(ti.stampaTabellone(gioco));
			TerminaleSingleton.longSleep();
			ViaImpl vi = new ViaImpl();
			vi.azioni(via, g, gioco);
			if (g.getPosizione() != 0) {
				ti.attivaCasella(g, gioco);
			}
			break;
		}
		case DIETRO3: {
			TerminaleSingleton.aggiornaLog("Vai indietro di 3 caselle. ");
			TerminaleSingleton.longSleep();
			g.setPosizione((g.getPosizione() - 3));
			// Se n<0, n%x sarà sempre n, quindi non serve mettere % sopra
			if (g.getPosizione() < 0)
				g.setPosizione(gioco.getTabellone().getCorrispondenza().size() + g.getPosizione());
			TerminaleSingleton.aggiornaLog(ti.stampaTabellone(gioco));
			TerminaleSingleton.longSleep();
			ti.attivaCasella(g, gioco);
			break;
		}
		case VAIALVIA: {
			TerminaleSingleton.aggiornaLog("Vai al via. ");
			TerminaleSingleton.longSleep();
			tab.getVia().setPosizionePartenza(g.getPosizione());
			g.setPosizione(0);
			tab.getVia().setPosizioneArrivo(0);
			TerminaleSingleton.aggiornaLog(ti.stampaTabellone(gioco));
			TerminaleSingleton.longSleep();
			ti.attivaCasella(g, gioco);
			break;
		}
		case PAGAPEROGNICASA: {
			TerminaleSingleton.aggiornaLog("Paga 40$ per ogni casa in tuo possesso. ");
			TerminaleSingleton.longSleep();
			n = 0;
			for (Proprieta p : gI.getMyProprieta(g))
				n += p.getNumCase();
			try {
				gI.paga(g, n * 40, false, gioco);
			} catch (SoldiInsufficientiException e) {
			}
			break;
		}
		case COMPRAPROPRIETàLIBERA: { // Non si può rifiutare di comprare
			TerminaleSingleton
					.aggiornaLog("Compra una delle Proprietà acquistabili; se non ce ne sono, guadagni 100$ ");
			TerminaleSingleton.longSleep();
			try {
				List<Proprieta> propLibere = tab.getListaProprieta().stream().filter(Proprieta::getAcquistabile)
						.collect(Collectors.toList());
				if (propLibere.size() == 0)
					throw new NoProprietaException("\nNon ci sono proprietà libere, quindi incassi 100$");

				// Gestione per giocatore umano
				if (!g.getIsVirtuale()) {
					n = TerminaleSingleton.inputMultiplo(propLibere);
					gI.conseguenzaAcquistoProprieta(g, propLibere.get(n), gioco);
				} else {
					// Gestione per giocatore virtuale
					ProprietaImpl pi = new ProprietaImpl();
					VirtualeImpl vi = new VirtualeImpl();
					for (int i = 0; i < gI.getMyProprieta(g).size() - 1; i++) {
						// Se ha 2 proprietà dello stesso colore (su cui non ha già una terzina),
						// ricerca una proprietà dello stesso colore
						if (gI.getMyProprieta(g).get(i).getColore()
								.equals(gI.getMyProprieta(g).get(i + 1).getColore())
								&& !pi.controllaGruppo(g, gI.getMyProprieta(g).get(i))) {
							String colore = gI.getMyProprieta(g).get(i).getColore();
							List<Proprieta> proprietàCercata = propLibere.stream()
									.filter(p -> p.getColore().equals(colore)).collect(Collectors.toList());
							if (proprietàCercata.size() != 0
									&& vi.controlloSoldi(g, proprietàCercata.get(0).getPrezzoAcquisto())) {
								gI.conseguenzaAcquistoProprieta(g, proprietàCercata.get(0), gioco);
								return;
							}
						}
					}
					// Se non ha preferenze, ne prende una qualsiasi
					UniformRandomProvider casuale = RandomSource.WELL_1024_A.create();
					n = casuale.nextInt(propLibere.size());
					gI.conseguenzaAcquistoProprieta(g, propLibere.get(0), gioco);
				}
			} catch (NoProprietaException e) {
				TerminaleSingleton.aggiornaLog(e.getMessage());
				TerminaleSingleton.shortSleep();
				gI.incassa(g, 100);
			}
			break;
		}
	
		}

	}

}
