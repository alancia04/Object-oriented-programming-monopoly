package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietàService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SoldiInsufficientiException;

public class ServiziImpl implements CasellaService, CaselleProprietàService {

	/**
	 * Aggiorna il prezzo di pagamento per tutti i servizi posseduti dal giocatore
	 * Il prezzo base aumenta di 10 per ogni servizio aggiuntivo oltre il primo
	 * 
	 * @param g        Il giocatore che possiede i servizi
	 * @param servizio Un esempio di servizio per ottenere il prezzo aggiornato
	 */
	@Override
	public <T extends CaselleProprietà> void aggiornaPrezzo(Giocatore g, T servizio) {
		// DA CONTROLLARE
		if (g.getMyStazioni().contains(servizio)) {
			int numeroServiziPosseduti = g.getMyServizi().size();
			// Calcola il bonus in base al numero di servizi posseduti
			// 1 servizii: +0 // 2 servizii: +10 // 3 servizi: +20
			int bonus = 10 * (numeroServiziPosseduti - 1);

			// Aggiorna il prezzo di pagamento per ogni servizio posseduto
			for (Servizi s : g.getMyServizi())
				s.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST + bonus);
			// Aggiorna il log
			TastieraSingleton.aggiornaLog(String.format(
					"\nCon una combo di %d servizi, ora i servizi di %s ricevono un bonus di %d$. "
							+ "Il loro affitto ora vale %d$ moltiplicato per il risultato di un lancio di dado",
					g.getMyServizi().size(), g.getNome(), bonus, g.getMyServizi().get(0).getPrezzoPagamento()));
	
		}
		// Se la stazione passata è stata venduta, il prezzo torna quello originale
		if (servizio.getAcquistabile()) {
			servizio.setPrezzoPagamento(TabelloneSingleton.PREZZO_PAGAMENTO_SERVIZI_COST);
		}
	}


	/**
	 * Gestisce le azioni quando un giocatore si trova su una casella "Servizi"
	 * 
	 * @param g     Il gioctore che si trova sul servizio
	 * @param gimpl L'istanza di {@link GiocoImpl}
	 */
	@Override
	public void azioni(Giocatore g, GiocoImpl gimpl) {
		TabelloneImpl ti = new TabelloneImpl();
		// Recupera il servizio sulla casella in cui si trova il giocatore
		Servizi servizio = (Servizi) ti.controllaPosizione(g, gimpl);
		TastieraSingleton.aggiornaLog(String.format("\n%s è finito su %s", g.getNome(), servizio));
		GiocatoreImpl gi = new GiocatoreImpl();

		if (servizio.getAcquistabile()) {
			// Gestione per giocatore umano
			if (!g.getIsVirtuale()) {
				System.out.println("\nVuoi comprare il servizio? \n0: Sì, 1: No");
				int scelta = TastieraSingleton.prendiInput(0, 1);

				if (scelta == 0) {
					gi.conseguenzaAcquistoProprietà(g, servizio, gimpl);
				} else { // if(scelta == 1)
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			} else {
				// Gestione per giocatore virtuale
				// Se il giocatore virtuale ha almeno 2 servizi o abbastanza soldi, acquista
				if (g.getPortafoglio() >= 200
						|| (g.getMyServizi().size() >= 2 && g.getPortafoglio() >= servizio.getPrezzoAcquisto())) {
					gi.conseguenzaAcquistoProprietà(g, servizio, gimpl);
				} else {
					TastieraSingleton.aggiornaLog(String.format("%s non ha acquistato la proprietà", g.getNome()));
				}
			}
		} else {
			// Gestione dell'affitto se il giocatore non possiede la stazione
			if (!g.getMyServizi().contains(servizio)) {
				Giocatore proprietario = CaselleProprietàImpl.trovaProprietario(servizio, gimpl);
				TastieraSingleton.aggiornaLog(
						String.format("\nLa proprietà è posseduta da %s: %s deve pagare un affitto di %d$ x dado",
								proprietario.getNome(), g.getNome(), servizio.getPrezzoPagamento()));
				int molt = gi.lancioDadi();
				System.out.println(String.format("\n%s ha tirato il dado ed è uscito %d: l'affitto è di %d$",
						g.getNome(), molt, molt * servizio.getPrezzoPagamento()));
				try {
					gi.paga(g, molt * servizio.getPrezzoPagamento(), gimpl, false);
				} catch (SoldiInsufficientiException e) {
				}
				// Controlla che sia il proprietario che l'ospite non stiano in bancarotta
				if (gimpl.getGioco().getGiocatori().contains(proprietario)
						&& gimpl.getGioco().getGiocatori().contains(g)) {
					gi.incassa(proprietario, molt * servizio.getPrezzoPagamento());
				}
			} else {
				System.out.println("Il servizio è già in tuo possesso");
			}
		}
	}
}
