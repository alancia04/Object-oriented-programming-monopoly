package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaCaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietàException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoTerzinaException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class VirtualeImpl extends GiocatoreImpl implements GiocatoreService {

	/**
	 * Questo metodo permette ad un giocatore virtuale di decidere cosa fare dopo
	 * aver lanciato i dadi
	 * <p>
	 * Il giocatore virtuale può scegliere di costruire case su proprietà se: 1.
	 * Possiede tutte le proprietà di una terzina e 2. Non ha raggiunto il numero
	 * massimo di case su nessuna delle sue proprietà.
	 * </p>
	 * <p>
	 * Se il giocatore virtuale non possiede tutte le proprietà di una terzina o non
	 * ha abbastanza denaro per costruire case, il metodo tenta di proporre uno
	 * scambio.
	 * </p>
	 * 
	 * @param g     Giocatore virtuale che sta eseguendo il turno
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void mosseTurno(Giocatore g, GiocoImpl gimpl) {
		ProprietàImpl pI = new ProprietàImpl();
		// Filtra le proprietà del giocatore per trovar quelle che appartengono
		// a terzine (gruppi di proprietà dello stesso colore)
		// e rimuove dalla lista le proprietà con 4 case
		List<Proprietà> terzine = g.getMyProprietà().stream().filter(p -> pI.controllaGruppo(g, p))
				.collect(Collectors.toList());
		terzine.removeIf(p -> p.getNumCase() == 4);

		try {
			// Controlla se conviene proprone uno scambio agli altri giocatori
			propostaScambio(g, gimpl);
		} catch (NoProprietàException e) {
		}

		// Se il portafoglio lo permette e terzine non rimane vuota vendendole per
		// pagare
		while (controlloSoldi(g, 250) && !terzine.isEmpty()) {
			try {
				pI.costruisciCasa(g, gimpl);
			} catch (NoTerzinaException | SoldiInsufficientiException e) {
				gimpl.cooldown();
				return;
			}
		}

		gimpl.cooldown();
	}

	/**
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare, se non si dispone di alcuna proprietà si
	 * va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, GiocoImpl gimpl) throws NoProprietàException {
		UniformRandomProvider random = RandomSource.WELL_1024_A.create();
		CaselleProprietàService impl = null;
		CaselleProprietà daVendere = null;

		while (!controlloSoldi(g, costo)) {

			if (g.getMyProprietà().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				throw new NoProprietàException(String.format("\n%s non hai proprietà da vendere!", g.getNome()));

				// Vendi servizi
			} else if (!g.getMyServizi().isEmpty()) {
				daVendere = g.getMyServizi().get(random.nextInt(g.getMyServizi().size()));
				g.getMyServizi().remove(daVendere);
				impl = new ServiziImpl();

				// Vendi stazioni
			} else if (!g.getMyStazioni().isEmpty()) {
				daVendere = g.getMyStazioni().get(random.nextInt(g.getMyStazioni().size()));
				g.getMyStazioni().remove(daVendere);
				impl = new StazioniImpl();

				// Vendi proprietà
			} else {
				ProprietàImpl pI = new ProprietàImpl();
				List<Proprietà> terzine = g.getMyProprietà().stream().filter(p -> pI.controllaGruppo(g, p))
						.collect(Collectors.toList());
				// Creato una nuova lista avente tutte le proprietà del giocatore, meno le
				// terzine
				List<Proprietà> nonTerzine = new ArrayList<>(g.getMyProprietà());
				nonTerzine.removeAll(terzine);
				// Lista delle proprietà con almeno 1 casa
				List<Proprietà> propConCase = g.getMyProprietà().stream().filter(p -> p.getNumCase() >= 1)
						.collect(Collectors.toList());

				// Se hai proprietà "sfuse"
				if (!nonTerzine.isEmpty()) {
					daVendere = nonTerzine.get(random.nextInt(nonTerzine.size()));
					g.getMyProprietà().remove(daVendere);
					impl = new ProprietàImpl();

					// Hai solo terzine
					// Vendi le case delle proprietà, da quelle che ne hanno di meno
				} else if (propConCase.size() > 0) {
					Proprietà propScelta = null;

					List<Proprietà> unaCasa = g.getMyProprietà().stream().filter(p -> (p.getNumCase() == 1))
							.collect(Collectors.toList());
					List<Proprietà> dueCase = g.getMyProprietà().stream().filter(p -> (p.getNumCase() == 2))
							.collect(Collectors.toList());
					List<Proprietà> treCase = g.getMyProprietà().stream().filter(p -> (p.getNumCase() == 3))
							.collect(Collectors.toList());
					List<Proprietà> quattroCase = g.getMyProprietà().stream().filter(p -> (p.getNumCase() == 4))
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
					TastieraSingleton.aggiornaLog(
							String.format("\n%s ha demolito una casa su %s", g.getNome(), propScelta.getNome()));
					propScelta.setNumCase(propScelta.getNumCase() - 1);
					pI.modificaCasa(g, propScelta);
					incassa(g, propScelta.getPrezzoCase() / 2);
					continue; // Vai al prossimo ciclo

					// Hai solo terzine senza case (perdi la terzina)
				} else {
					daVendere = terzine.get(random.nextInt(terzine.size()));
					TastieraSingleton.aggiornaLog(String.format("%s ha perso la terzina di %s!"
							+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
							g.getNome(), daVendere.getNome()));
					g.getMyProprietà().remove(daVendere);
					impl = new ProprietàImpl();
				}

			}

			// Completo la vendita di proprietà
			TastieraSingleton.aggiornaLog(
					String.format("\n%s ha venduto %s e la proprietà è tornata disponibile sul tabellone\n",
							g.getNome(), daVendere.getNome()));
			incassa(g, daVendere.getPrezzoAcquisto() / 2);
			daVendere.setAcquistabile(true);
			impl.aggiornaPrezzo(g, daVendere);

		}

		try {
			paga(g, costo, gimpl, false);
		} catch (SoldiInsufficientiException e) {
		}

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
			if (g.getMyProprietà().get(i).getColor().equals(g.getMyProprietà().get(i + 1).getColor())
					&& !pi.controllaGruppo(g, g.getMyProprietà().get(i))) {
				Color colore = g.getMyProprietà().get(i).getColor();
				List<Giocatore> nuovaListaGiocatori = new ArrayList<>();
				nuovaListaGiocatori.addAll(gimpl.getGioco().getGiocatori());
				nuovaListaGiocatori.remove(g);
				for (Giocatore gScambio : nuovaListaGiocatori) {
					List<Color> coloriProp = gScambio.getMyProprietà().stream().map(Proprietà::getColor)
							.collect(Collectors.toList());
					if (coloriProp.contains(colore)) {
						Proprietà pRichiesta = gScambio.getMyProprietà().stream()
								.filter(proprietà -> proprietà.getColor().equals(colore)).collect(Collectors.toList())
								.get(0);
						
						if (g.getMyServizi().size() == 1 && (pRichiesta.getPrezzoAcquisto() - g.getMyServizi().get(0).getPrezzoAcquisto()) < 50) {
							getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
									g.getMyServizi().get(0), pRichiesta, gimpl);
						} else {
							List<Proprietà> propScambiabili = g.getMyProprietà().stream()
									.filter(proprietà -> (!(proprietà.getColor().equals(colore))
											&& !(pi.controllaGruppo(g, proprietà))))
									.collect(Collectors.toList());
							if (!(propScambiabili.isEmpty())) {
								UniformRandomProvider random = RandomSource.WELL_1024_A.create();
								Proprietà pProposta = propScambiabili.get(random.nextInt(propScambiabili.size()));
								getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
										pProposta, pRichiesta, gimpl);
							} else if (g.getMyStazioni().size() == 1 && (pRichiesta.getPrezzoAcquisto() - g.getMyStazioni().get(0).getPrezzoAcquisto()) < 50){
								getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
										g.getMyStazioni().get(0), pRichiesta, gimpl);
							} else if (controlloSoldi(g, pRichiesta.getPrezzoAcquisto() + 120)) {
								int sProposta = pRichiesta.getPrezzoAcquisto() + 20;
								getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.COMPRARE, g, gScambio,
										sProposta, 0, null, pRichiesta, gimpl);
							}
						}
						
						/*
						List<Proprietà> propScambiabili = g.getMyProprietà().stream()
								.filter(proprietà -> (!(proprietà.getColor().equals(colore))
										&& !(pi.controllaGruppo(g, proprietà))))
								.collect(Collectors.toList());
						
						// Se ho proprietà di non terzina, propongo uno scambio con quella
						if (!(propScambiabili.isEmpty())) {
							UniformRandomProvider random = RandomSource.WELL_1024_A.create();
							Proprietà pProposta = propScambiabili.get(random.nextInt(propScambiabili.size()));
							getUmanoVirtualeImpl(gioc).rispostaScambio(ModScambi.SCAMBIARE, g, gioc, 0, 0,
									pProposta, pRichiesta, gimpl);
									
							// Se non posso fare scambi, cerco di comprarla se ho abbastanza soldi
						} else if (controlloSoldi(g, pRichiesta.getPrezzoAcquisto() + 70)) {
							int sProposta = pRichiesta.getPrezzoAcquisto() + 20;
							getUmanoVirtualeImpl(gioc).rispostaScambio(ModScambi.COMPRARE, g, gioc,
									sProposta, 0, null, pRichiesta, gimpl);
						}
						return;
						*/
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
	public <T extends CaselleProprietà> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario,
			int sProposta, int sRichiesta, T pProposta, T pRichiesta, GiocoImpl gimpl) {
		StringBuilder sb = new StringBuilder();
		sb.append("\n ~ ~ ~ ~ ~ Nuovo scambio proposto! ~ ~ ~ ~ ~ \n");
		sb.append(String.format("\nMittente: %s \nDestinatario: %s", mittente.getNome(), destinatario.getNome()));
		sb.append(String.format("\nProposta: %s \nRichiesta: %s\n",
				((sProposta == 0) ? pProposta.getNome() : sProposta + "$"),
				((sRichiesta == 0) ? pRichiesta.getNome() : sRichiesta + "$")));
		TastieraSingleton.aggiornaLog(sb.toString());

		if (mod == ModScambi.VENDERE) { // Il virtuale compra una proprietà
			// Il virtuale accetta se massimo la proprietà la paga 70 in più del prezzo di
			// acquisto
			if (destinatario.getPortafoglio() >= 300 && (pProposta.getPrezzoAcquisto() + 70) - sRichiesta >= 0) {
				TastieraSingleton.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
				risoluzioneScambio(ModScambi.COMPRARE, destinatario, mittente, sRichiesta, 0, null, pProposta,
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
					TastieraSingleton.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
					risoluzioneScambio(ModScambi.VENDERE, destinatario, mittente, 0, sProposta, pRichiesta, null,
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
					TastieraSingleton.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
					risoluzioneScambio(ModScambi.SCAMBIARE, mittente, destinatario, 0, 0, pProposta, pRichiesta,
							gimpl);
					return;
				}
			}
		}
		TastieraSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", destinatario.getNome()));
	}
}