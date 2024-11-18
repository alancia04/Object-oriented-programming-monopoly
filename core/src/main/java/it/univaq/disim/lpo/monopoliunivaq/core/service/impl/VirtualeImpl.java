package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.CaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaCaselleProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ListaProprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.ModScambi;
import it.univaq.disim.lpo.monopoliunivaq.core.service.NoProprietaException;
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
	public void mosseTurno(Giocatore g, Gioco gioco) {
		ProprietaImpl pI = new ProprietaImpl();
		// Filtra le proprietà del giocatore per trovar quelle che appartengono
		// a terzine (gruppi di proprietà dello stesso colore)
		// e rimuove dalla lista le proprietà con 4 case
		List<Proprieta> terzine = g.getMyProprieta().stream().filter(p -> pI.controllaGruppo(g, p))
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
	 * Questo metodo permette di vendere delle proprietà nel caso in cui non si
	 * hanno abbastanza soldi per pagare, se non si dispone di alcuna proprietà si
	 * va in bancarotta
	 */
	@Override
	public void vendiProprietà(Giocatore g, int costo, Gioco gioco) throws NoProprietaException {
		UniformRandomProvider random = RandomSource.WELL_1024_A.create();
		CaselleProprietaService impl = null;
		CaselleProprieta daVendere = null;

		while (!controlloSoldi(g, costo)) {

			if (g.getMyProprieta().isEmpty() && g.getMyServizi().isEmpty() && g.getMyStazioni().isEmpty()) {
				throw new NoProprietaException(String.format("\n%s non hai proprietà da vendere!", g.getNome()));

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
				ProprietaImpl pI = new ProprietaImpl();
				List<Proprieta> terzine = g.getMyProprieta().stream().filter(p -> pI.controllaGruppo(g, p))
						.collect(Collectors.toList());
				// Creato una nuova lista avente tutte le proprietà del giocatore, meno le
				// terzine
				List<Proprieta> nonTerzine = new ArrayList<>(g.getMyProprieta());
				nonTerzine.removeAll(terzine);
				// Lista delle proprietà con almeno 1 casa
				List<Proprieta> propConCase = g.getMyProprieta().stream().filter(p -> p.getNumCase() >= 1)
						.collect(Collectors.toList());

				// Se hai proprietà "sfuse"
				if (!nonTerzine.isEmpty()) {
					daVendere = nonTerzine.get(random.nextInt(nonTerzine.size()));
					g.getMyProprieta().remove(daVendere);
					impl = new ProprietaImpl();

					// Hai solo terzine
					// Vendi le case delle proprietà, da quelle che ne hanno di meno
				} else if (propConCase.size() > 0) {
					Proprieta propScelta = null;

					List<Proprieta> unaCasa = g.getMyProprieta().stream().filter(p -> (p.getNumCase() == 1))
							.collect(Collectors.toList());
					List<Proprieta> dueCase = g.getMyProprieta().stream().filter(p -> (p.getNumCase() == 2))
							.collect(Collectors.toList());
					List<Proprieta> treCase = g.getMyProprieta().stream().filter(p -> (p.getNumCase() == 3))
							.collect(Collectors.toList());
					List<Proprieta> quattroCase = g.getMyProprieta().stream().filter(p -> (p.getNumCase() == 4))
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
					TastieraSingleton.aggiornaLog(String.format(
							"%s ha perso la terzina di %s!"
									+ "\nLe proprietà della stesso colore perdono tutte le case (se ne avevano)",
							g.getNome(), daVendere.getNome()));
					g.getMyProprieta().remove(daVendere);
					impl = new ProprietaImpl();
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
			paga(g, costo, false, gioco);
		} catch (SoldiInsufficientiException e) {
		}

	}

	@Override
	public void propostaScambio(Giocatore g, Gioco gioco) throws NoProprietaException {
		ProprietaImpl pi = new ProprietaImpl();
		Proprieta propCoppia = null;
		for (int i = 0; i < g.getMyProprieta().size() - 1; i++) {
			// Se ha 2 proprietà dello stesso colore (su cui non ha già una terzina),
			// ricerca una proprietà dello stesso colore
			if (g.getMyProprieta().get(i).getValEnum().getColor().equals(g.getMyProprieta().get(i + 1).getValEnum().getColor())
					&& !pi.controllaGruppo(g, g.getMyProprieta().get(i))) 
					propCoppia = g.getMyProprieta().get(i);
		}
		if(propCoppia == null)
			return;
			
		Color colore = propCoppia.getValEnum().getColor();
		List<Giocatore> nuovaListaGiocatori = new ArrayList<>();
		nuovaListaGiocatori.addAll(gioco.getGiocatori());
		nuovaListaGiocatori.remove(g);
		for (Giocatore gScambio : nuovaListaGiocatori) {
			List<Color> coloriProp = gScambio.getMyProprieta().stream().map(Proprieta::getValEnum).map(ListaProprieta::getColor)
					.collect(Collectors.toList());
			if (coloriProp.contains(colore)) {
				Proprieta pRichiesta = gScambio.getMyProprieta().stream()
						.filter(proprietà -> proprietà.getValEnum().getColor().equals(colore)).collect(Collectors.toList())
						.get(0);
				
				if (g.getMyServizi().size() == 1 && (pRichiesta.getPrezzoAcquisto() - g.getMyServizi().get(0).getPrezzoAcquisto()) < 50) {
					getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
							g.getMyServizi().get(0), pRichiesta, gioco);
				} else {
					List<Proprieta> propScambiabili = g.getMyProprieta().stream()
							.filter(proprietà -> (!(proprietà.getValEnum().getColor().equals(colore))
									&& !(pi.controllaGruppo(g, proprietà))))
							.collect(Collectors.toList());
					if (!(propScambiabili.isEmpty())) {
						UniformRandomProvider random = RandomSource.WELL_1024_A.create();
						Proprieta pProposta = propScambiabili.get(random.nextInt(propScambiabili.size()));
						getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
								pProposta, pRichiesta, gioco);
					} else if (g.getMyStazioni().size() == 1 && (pRichiesta.getPrezzoAcquisto() - g.getMyStazioni().get(0).getPrezzoAcquisto()) < 50){
						getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.SCAMBIARE, g, gScambio, 0, 0,
								g.getMyStazioni().get(0), pRichiesta, gioco);
					} else if (controlloSoldi(g, pRichiesta.getPrezzoAcquisto() + 120)) {
						int sProposta = pRichiesta.getPrezzoAcquisto() + 20;
						getUmanoVirtualeImpl(gScambio).rispostaScambio(ModScambi.COMPRARE, g, gScambio,
								sProposta, 0, null, pRichiesta, gioco);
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
	public <T extends CaselleProprieta> void rispostaScambio(ModScambi mod, Giocatore mittente, Giocatore destinatario,
			int sProposta, int sRichiesta, T pProposta, T pRichiesta, Gioco gioco) {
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
			if ((pProposta.getPrezzoAcquisto() + 70) - sRichiesta >= 0) {
				TastieraSingleton.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
				risoluzioneScambio(ModScambi.COMPRARE, destinatario, mittente, sRichiesta, 0, null, pProposta, gioco);
				return;
			}
		}

		if (mod == ModScambi.COMPRARE) { // Il virtuale vende una proprietà
			ProprietaImpl pI = new ProprietaImpl();
			// Verifica se lo scambio conviene
			if ((sProposta - (pRichiesta.getPrezzoAcquisto() - 20)) >= 0) {
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CaselleProprietaImpl.getTipoProprieta(pRichiesta).equals(ListaCaselleProprieta.PROPRIETA)
						|| !pI.controllaGruppo(destinatario, (Proprieta) pRichiesta)) {
					TastieraSingleton
							.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
					risoluzioneScambio(ModScambi.VENDERE, destinatario, mittente, 0, sProposta, pRichiesta, null,
							gioco);
					return;
				}
			}
		}

		if (mod == ModScambi.SCAMBIARE) { // Scambio di proprietà
			ProprietaImpl pI = new ProprietaImpl();
			// Verifica se lo scambio conviene
			if (pRichiesta.getPrezzoAcquisto() - pProposta.getPrezzoAcquisto() < 80) {
				// Se è una proprietà e ha la terzina, non fa lo scambio; rovescio la condizione
				// con DeMorgan
				if (!CaselleProprietaImpl.getTipoProprieta(pRichiesta).equals(ListaCaselleProprieta.PROPRIETA)
						|| !pI.controllaGruppo(destinatario, (Proprieta) pRichiesta)) {
					TastieraSingleton
							.aggiornaLog(String.format("\n%s ha accettato lo scambio", destinatario.getNome()));
					risoluzioneScambio(ModScambi.SCAMBIARE, mittente, destinatario, 0, 0, pProposta, pRichiesta, gioco);
					return;
				}
			}
		}
		TastieraSingleton.aggiornaLog(String.format("%s ha rifiutato lo scambio!", destinatario.getNome()));
	}
}