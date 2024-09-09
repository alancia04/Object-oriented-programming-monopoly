package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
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
		ProprietàImpl pI = new ProprietàImpl();
		// Filtra le proprietà del giocatore per trovar quelle che:
		// 1. Appartengono a terzine (gruppi di proprietà dello stesso colore)
		// 2. Non hanno già il numero massimo di case(4)
		List<Proprietà> terzine = g.getMyProprietà().stream()
				.filter(p -> pI.controllaGruppo(g, p) && p.getNumCase() < 4).collect(Collectors.toList());

		// Se il giocatore non ha proprietà che soddisfano i criteri per la costruzione
		// di case
		if (terzine.isEmpty()) {
			try {
				// Proprone uno scambio agli altri giocatori
				propostaScambio(g, gimpl);
			} catch (NoProprietàException e) {
				// Gestisce l'eccezione
				System.out.println(e.getMessage());
			}
		} else if (g.getPortafoglio() >= 250) {
			// Se ci sono terzine, scegli una proprietà casuale e aggiungi una casa
			int scelta = new Random().nextInt(terzine.size());
			pI.casaAggiunta(g, terzine.get(scelta));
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
			} else {
				int cont = 0;
				HashMap<Integer, CaselleProprietà> mappa = new HashMap<>();
				for (Proprietà p : g.getMyProprietà()) {
					mappa.put(cont++, p);
				}
				int casoProp = cont;
				for (Servizi s : g.getMyServizi()) {
					mappa.put(cont++, s);
				}
				int casoServ = cont;
				for (Stazioni s : g.getMyStazioni()) {
					mappa.put(cont++, s);
				}
				Random random = new Random();
				int n = random.nextInt(cont);
				CaselleProprietà daVendere = mappa.get(n);

				if (n <= casoProp && daVendere instanceof Proprietà) {
					((Proprietà) daVendere).setNumCase(0);
					g.getMyProprietà().remove(mappa.get(n));
				} else if (n > casoProp && n <= casoServ && daVendere instanceof Servizi) {
					g.getMyServizi().remove(mappa.get(n));
				} else {
					g.getMyStazioni().remove(mappa.get(n));
				}

//	            // Vendi la proprietà
//	            if (n < casoProp && daVendere instanceof Proprietà) {
//	                ((Proprietà) daVendere).setNumCase(0); // Resetta il numero di case
//	                g.getMyProprietà().remove(daVendere); // Rimuove dalla lista delle proprietà
//	            } else if (n >= casoProp && n < casoServ && daVendere instanceof Servizi) {
//	                g.getMyServizi().remove(daVendere); // Rimuove dalla lista dei servizi
//	            } else if (daVendere instanceof Stazioni) {
//	                g.getMyStazioni().remove(daVendere); // Rimuove dalla lista delle stazioni
//	            }
//				gI.incassa(g, mappa.get(n).getPrezzoAcquisto()/2);
//				daVendere.setAcquistabile(true);

				gI.incassa(g, mappa.get(n).getPrezzoAcquisto() / 2);
				daVendere.setAcquistabile(true);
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
	public void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta,
			int sRichiesta, CaselleProprietà pProposta, CaselleProprietà pRichiesta, GiocoImpl gimpl) {
		StringBuilder sb = new StringBuilder();
		sb.append("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~ \n");
		sb.append(String.format("\nMittente: %s \nDestinatario: %s", mittente.getNome(), destinatario.getNome()));
		sb.append(String.format("\nProposta: %s \nRichiesta: %s",
				((sProposta == 0) ? pProposta.getNome() : sProposta + "$"),
				((sRichiesta == 0) ? pRichiesta.getNome() : sRichiesta + "$")));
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
				if (!CaselleProprietàImpl.getTipoProprietà(pRichiesta).equals(ListaCaselleProprietà.PROPRIETà)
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
				if (!CaselleProprietàImpl.getTipoProprietà(pRichiesta).equals(ListaCaselleProprietà.PROPRIETà)
						|| !pI.controllaGruppo(destinatario, (Proprietà) pRichiesta)) {
					gI.risoluzioneScambio(ModScambi.SCAMBIARE, mittente, destinatario, 0, 0, pProposta, pRichiesta,
							gimpl);
					return;
				}
			}
		}
		TastieraSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", destinatario.getNome()));
	}
}