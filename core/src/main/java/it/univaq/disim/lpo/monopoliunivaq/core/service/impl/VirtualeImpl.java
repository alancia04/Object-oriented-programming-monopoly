package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;

public class VirtualeImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * Questo metodo permette ad un giocatore virtuale di decidere cosa fare dopo
	 * aver lanciato i dadi
	 * 
	 * Il giocatore virtuale può scegliere di costruire case su proprietà se: 1.
	 * Possiede tutte le proprietà di una terzina e 2. Non ha raggiunto il numero
	 * massimo di case su nessuna delle sue proprietà.
	 * 
	 * Se il giocatore virtuale non possiede tutte le proprietà di una terzina o non
	 * ha abbastanza denaro per costruire case, il metodo tenta di proporre uno
	 * scambio.
	 * 
	 * @param g     Giocatore che sta eseguendo il turno. Deve essere un giocatore
	 *              virtuale.
	 * @param gimpl Istantanea del gioco in corso, necessaria per operazioni come il
	 *              pagamento e la proposta di scambio
	 */
	@Override
	public void mosseTurno(Giocatore g, GiocoImpl gimpl) {
		TastieraSingleton.cooldown();
		
		ProprietàImpl pI = new ProprietàImpl();
		// Filtra le proprietà del giocatore per trovar quelle che appartengono
		// a terzine (gruppi di proprietà dello stesso colore)
		// e rimuove dalla lista le proprietà con 0 case
		List<Proprietà> terzine = g.getMyProprietà().stream()
				.filter(p -> pI.controllaGruppo(g, p)).collect(Collectors.toList());
		terzine.removeIf(p -> p.getNumCase() == 4);
		
		// Se il giocatore non ha proprietà che soddisfano i criteri per la costruzione
		// di case
		if (terzine.isEmpty()) {
			try {
				// Controlla se conviene proprone uno scambio agli altri giocatori
				propostaScambio(g, gimpl);
			} catch (NoProprietàException e) {
				// Gestisce l'eccezione
				System.out.println(e.getMessage());
			}
			return;
		} else {
			// Se il portafoglio lo permette e terzine non rimane vuota	
			while (g.getPortafoglio() >= 250 && !terzine.isEmpty()) {	
				terzine.removeIf(p -> p.getNumCase() == 4);
				if (!terzine.isEmpty()) {
					int scelta = new Random().nextInt(terzine.size());
					// Aggiunge alle proprietà delle terzina una casa
					pI.casaAggiunta(g, terzine.get(scelta));
					GiocatoreImpl gI = new GiocatoreImpl();
					gI.paga(g, terzine.get(scelta).getPrezzoCase(), gimpl);
				}
			}
		}
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare, se non si dispone di alcuna proprietà si
	 * va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) {
		GiocatoreImpl gI = new GiocatoreImpl();
		while (g.getPortafoglio() <= costo) {
			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				gI.bancarotta(gimpl, g);
				return;
			
			} else if (!g.getMyServizi().isEmpty()) {
				Servizi daVendere = g.getMyServizi().get(0);
				g.getMyServizi().remove(0);
				gI.incassa(g, daVendere.getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
				
			} else if (!g.getMyStazioni().isEmpty()) {
				Stazioni daVendere = g.getMyStazioni().get(0);
				g.getMyStazioni().remove(0);
				gI.incassa(g, daVendere.getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
				
			} else {	// non ha ne stazioni ne servizi
				ProprietàImpl pI = new ProprietàImpl();
				List<Proprietà> terzine = g.getMyProprietà().stream()
						.filter(p -> pI.controllaGruppo(g, p)).collect(Collectors.toList());
				
				// Creato una nuova lista avente tutte le proprietà del giocatore, meno le terzine
				List <Proprietà> nonTerzine = new ArrayList<>(g.getMyProprietà());
				// removeAll rimuove dalla lista tutti gli elementi contenenti nella collezione "terzine"
				nonTerzine.removeAll(terzine);
					
				if (nonTerzine.isEmpty()) {		// si hanno solo terzine
					Random random = new Random();
					List <Proprietà> zeroCase = g.getMyProprietà().stream()
							.filter(p -> (p.getNumCase() == 0)).collect(Collectors.toList());
					
					if (!zeroCase.isEmpty() ) {	// 0 case non è vuoto
						int scelta = random.nextInt(zeroCase.size());
						Proprietà p = zeroCase.get(scelta);
						g.getMyProprietà().remove(p);
						Color colore = p.getColor();
						List <Proprietà> propStessoColore = g.getMyProprietà().stream()
								.filter(proprietà->proprietà.getColor().equals(colore)).collect(Collectors.toList());
						Proprietà p1 = propStessoColore.get(0);
						Proprietà p2 = propStessoColore.get(1);
						p1.setNumCase(0);
						pI.aggiornaPrezzo(g, p1);
						p2.setNumCase(0);
						pI.aggiornaPrezzo(g, p2);
						gI.incassa(g, p.getPrezzoAcquisto() / 2);
						p.setAcquistabile(true);
						
					} else {	// 0 case è vuoto
						List <Proprietà> unaCasa = g.getMyProprietà().stream()
								.filter(p -> (p.getNumCase() == 1)).collect(Collectors.toList());
						
						if (!unaCasa.isEmpty()) {	// 1 casa non è vuoto
							int scelta = random.nextInt(unaCasa.size());
							Proprietà p = unaCasa.get(scelta);
							g.getMyProprietà().remove(p);
							gI.incassa(g, p.getPrezzoCase() / 2);
							p.setNumCase(0);
							pI.casaRimossa(g, p);
							p.setAcquistabile(true);
							
						} else {	// 1 casa è vuoto
							List <Proprietà> dueCase = g.getMyProprietà().stream()
									.filter(p -> (p.getNumCase() == 2)).collect(Collectors.toList());
							
							if (!dueCase.isEmpty()) {	// 2 casa non è vuoto
								int scelta = random.nextInt(dueCase.size());
								Proprietà p = dueCase.get(scelta);
								g.getMyProprietà().remove(p);
								gI.incassa(g, p.getPrezzoCase() / 2);
								p.setNumCase(1);
								pI.casaRimossa(g, p);
								p.setAcquistabile(true);
								
							} else {		// 2 case è vuoto
								List <Proprietà> treCase = g.getMyProprietà().stream()
										.filter(p -> (p.getNumCase() == 3)).collect(Collectors.toList());
								
								if (!treCase.isEmpty()) { 	//3 case non è vuoto
									int scelta = random.nextInt(treCase.size());
									Proprietà p = treCase.get(scelta);
									g.getMyProprietà().remove(p);
									gI.incassa(g, p.getPrezzoCase() / 2);
									p.setNumCase(2);
									pI.casaRimossa(g, p);
									p.setAcquistabile(true);
									
								} else {		// 3 case è vuoto quindi 4 non sarà vuoto
									List <Proprietà> quattroCase = g.getMyProprietà().stream()
											.filter(p -> (p.getNumCase() == 4)).collect(Collectors.toList());
									int scelta = random.nextInt(quattroCase.size());
									Proprietà p = quattroCase.get(scelta);
									g.getMyProprietà().remove(p);
									gI.incassa(g, p.getPrezzoCase() / 2);
									p.setNumCase(3);
									pI.casaRimossa(g, p);
									p.setAcquistabile(true);
								}
								
							}
						}
						
					}
					
				} else {	// si hanno anche non terzine
					Random random = new Random();
					int scelta = random.nextInt(nonTerzine.size());
					Proprietà p = nonTerzine.get(scelta);
					g.getMyProprietà().remove(p);
					gI.incassa(g, p.getPrezzoAcquisto() / 2);
					p.setAcquistabile(true);
					
				}
			}
		}
		gI.paga(g, costo, gimpl);
	}

	/**
	 * 
	 */
	@Override
	public void propostaScambio(Giocatore g, GiocoImpl gimpl) throws NoProprietàException {
		ProprietàImpl pi = new ProprietàImpl();
		for (int i = 0; i < g.getMyProprietà().size() - 1; i++) {
			// Se ha 2 proprietà dello stesso colore (su cui non ha già una terzina),
			// ricerca una proprietà dello stesso colore
			if (g.getMyProprietà().get(i).getColor().equals(g.getMyProprietà().get(i + 1).getColor()) && !pi.controllaGruppo(g, g.getMyProprietà().get(i))) {
				Color colore = g.getMyProprietà().get(i).getColor();
				List<Giocatore> nuovaListaGiocatori = new ArrayList<>();
				nuovaListaGiocatori.addAll(gimpl.getGioco().getGiocatori());
				nuovaListaGiocatori.remove(g);
				for (Giocatore gioc : nuovaListaGiocatori) {
					List<Color> coloriProp = gioc.getMyProprietà().stream().map(Proprietà::getColor)
							.collect(Collectors.toList());
					if (coloriProp.contains(colore)) {
						Proprietà pRichiesta = gioc.getMyProprietà().stream()
								.filter(proprietà -> proprietà.getColor().equals(colore)).collect(Collectors.toList())
								.get(0);
						if (g.getMyProprietà().size() >= 3) {
							Proprietà pProposta = g.getMyProprietà().stream()
									.filter(proprietà -> !(proprietà.getColor().equals(colore)))
									.collect(Collectors.toList()).get(0);
							GiocatoreImpl.getUmanoVirtualeImpl(gioc).rispostaScambio(ModScambi.SCAMBIARE, g, gioc, 0, 0,
									pProposta, pRichiesta, gimpl);

						} else if (g.getPortafoglio() >= 150) {
							int sProposta = pRichiesta.getPrezzoAcquisto() - 20;
							GiocatoreImpl.getUmanoVirtualeImpl(gioc).rispostaScambio(ModScambi.COMPRARE, g, gioc,
									sProposta, 0, null, pRichiesta, gimpl);
						}
						return;
					}
				}
			}
		}
	}

	/**
	 * Questo metodo permette ad un giocatore umano di rispondere ad uno scambio che
	 * gli è stato proposto da un altro giocatore
	 */
	@Override
	public <T extends CaselleProprietà> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, T pProposta, T pRichiesta, GiocoImpl gimpl) {
		StringBuilder sb = new StringBuilder();
		sb.append("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~ \n");
		sb.append(String.format("\nMittente: %s \nDestinatario: %s", mittente.getNome(), destinatario.getNome()));
		sb.append(String.format("\nProposta: %s \nRichiesta: %s",
				((sProposta == 0) ? pProposta.getNomeColorato() : sProposta + "$"),
				((sRichiesta == 0) ? pRichiesta.getNomeColorato() : sRichiesta + "$")));
		TastieraSingleton.aggiornaLog(sb.toString());

		GiocatoreImpl gI = new GiocatoreImpl();
		if (mod == ModScambi.VENDERE) { // Il virtuale compra una proprietà
			// Il virtuale accetta se massimo la proprietà la paga 70 in più del prezzo di
			// acquisto
			if (destinatario.getPortafoglio() >= 300 && (pProposta.getPrezzoAcquisto() + 70) - sRichiesta >= 0) {
				gI.risoluzioneScambio(ModScambi.COMPRARE, destinatario, mittente, sRichiesta, 0, null, pProposta,
						gimpl);
				return;
			}
		}

		if (mod == ModScambi.COMPRARE) { // Il virtuale vende una proprietà
			ProprietàImpl pI = new ProprietàImpl();
			// Verifica se lo scambio conviene
			if ((sProposta - (pRichiesta.getPrezzoAcquisto() - 20)) >= 0) { 
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CaselleProprietàImpl.getTipoProprietà(pRichiesta.getNome()).equals(ListaCaselleProprietà.PROPRIETà)
						|| !pI.controllaGruppo(destinatario, (Proprietà) pRichiesta)) {
					gI.risoluzioneScambio(ModScambi.VENDERE, destinatario, mittente, 0, sProposta, pRichiesta, null,
							gimpl);
					return;
				}
			}
		}

		if (mod == ModScambi.SCAMBIARE) { // Scambio di proprietà
			ProprietàImpl pI = new ProprietàImpl();
			// Verifica se lo scambio conviene
			if (pRichiesta.getPrezzoAcquisto() - pProposta.getPrezzoAcquisto() < 80) {
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CaselleProprietàImpl.getTipoProprietà(pRichiesta.getNome()).equals(ListaCaselleProprietà.PROPRIETà)
						|| !pI.controllaGruppo(destinatario, (Proprietà) pRichiesta)) {
					gI.risoluzioneScambio(ModScambi.SCAMBIARE, mittente, destinatario, 0, 0, pProposta, pRichiesta,
							gimpl);
					return;
				}
			}
		}
		TastieraSingleton.aggiornaLog(String.format(" %s ha rifiutato lo scambio!", destinatario.getNome()));
	}
}