package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaNomiGiocatoriVirtuali;

public class GiocoImpl {

	// E' un po' cheattare, non so ancora bene come gestire dataModel e Impl
	private Gioco gioco;
	private TastieraSingleton tastiera;

	public GiocoImpl(Gioco g) {
		gioco = g;
		tastiera=TastieraSingleton.getIstanza();
	}

	public void iniziaPartita() {

		System.out.println("Benvenuto a MonopoliUnivaq!");

		System.out.println("In quanti giocate? (2-6)");
		int n = TastieraSingleton.prendiInput(2, 6);

		System.out.println("Quanti giocatori virtuali?");
		int v = TastieraSingleton.prendiInput(0, n);

		creaGiocatori(n, v);
		for (Giocatore elem : gioco.getGiocatori())
			System.out.println(elem);
		System.out.println("");

		TabelloneImpl tabImpl = new TabelloneImpl(gioco.getTabellone());
		tabImpl.creaTabellone(n);
		System.out.println("Tabellone: ");
		System.out.println(gioco.getTabellone().getCorrispondenza());
		System.out.println("");

		ImprevistiImpl ii = new ImprevistiImpl();
		ii.creaMazzo(gioco.getTabellone().getImprevisti());
		ProbabilitàImpl pi = new ProbabilitàImpl();
		pi.creaMazzo(gioco.getTabellone().getProbabilità());

		gioco.setGiocatori(ordinaGiocatori(gioco.getGiocatori()));
		System.out.println("");
		System.out.println("Ordine dei giocatori: ");
		for (Giocatore elem : gioco.getGiocatori())
			System.out.println(elem.getNome());
		System.out.println("");

	}

	public void creaGiocatori(int n, int v) {

		int c = 0;
		for (int i = 0; i < v; i++) {
			gioco.getGiocatori().add(new Virtuale(ListaNomiGiocatoriVirtuali.values()[c].name()));
			c++;
		}

		for (int i = 0; i < n - v; i++) {
			System.out.println("Inserisci nome giocatore: ");
			gioco.getGiocatori().add(new Umano(tastiera.leggiStringa()));
		}

	}

	public static List<Giocatore> ordinaGiocatori(List<Giocatore> lista) {

		GiocatoreImpl gi = new GiocatoreImpl();
		System.out.println("Lanciate i dadi per stabilire l'ordine. ");
		HashMap<Integer, Giocatore> mappa = new HashMap<>();
		HashMap<Integer, List<Giocatore>> mappaPareggi = new HashMap<>();
		for (Giocatore elem : lista) {
			int lancio1 = gi.lancioDadi();
			int lancio2 = gi.lancioDadi();
			int lancioS = lancio1 + lancio2; // Il giocatore esegue un lancio
			System.out.println("Lancio di " + elem.getNome() + ": " + lancio1 + ", " + lancio2 + " = " + lancioS);

			if (!mappa.containsKey(lancioS)) { // Se il lancio non è stato già registrato, aggiungo il giocatore alla
												// mappa
				mappa.put(lancioS, elem);
			} else {
				if (!mappaPareggi.containsKey(lancioS)) { // Altrimenti vuol dire che 2 giocatori hanno effettuato lo
															// stesso lancio e saranno quindi a pari merito nella
															// classifica, dovranno quindi disputare uno spareggio
					List<Giocatore> listaPareggi = new ArrayList<>();
					listaPareggi.add(mappa.get(lancioS)); // Aggiungo il giocatore già mappato da quel lancio
					listaPareggi.add(elem); // Aggiungo il giocatore corrente che è in pareggio
					mappaPareggi.put(lancioS, listaPareggi); // Associo al lancio comune la lista dei giocatori in
																// pareggio
				} else {
					mappaPareggi.get(lancioS).add(elem); // Se esiste già una lista di giocatori in spareggio su quel
															// lancio, dovrò solo aggiungere il nuovo giocatore a quella
															// lista già esistente
				}
			}

		}

		TreeMap<Integer, Giocatore> ordinato = new TreeMap<>();
		ordinato.putAll(mappa); // Mappa ordinata in ordine crescente

		List<Giocatore> classifica = new ArrayList<>();

		while (!ordinato.isEmpty()) {
			int prima = ordinato.lastKey(); // Prendo il lancio maggiore della classifica

			if (!mappaPareggi.containsKey(prima)) { // Se il lancio non è oggetto di un pareggio, aggiungo il giocatore
													// alla classifica finale
				classifica.add(ordinato.get(prima));
			} else {
				System.out.println(""); // Altrimenti, aggiungo alla classifica la lista dopo lo spareggio, cioè la
										// lista risultante dal richiamare il metodo stesso su quella sotto-lista
				System.out.println("C'è stato un pareggio!");
				classifica.addAll(ordinaGiocatori(mappaPareggi.get(prima)));
			}
			ordinato.remove(prima);
		}

		return classifica;

	}

	//Magari da ottimizzare senza isVirtuale e con metodi generics (?)
	public void gioco() {

		Giocatore gTurno = null;
		boolean isVirtuale=false;
		while (continuaGioco()) {
			isVirtuale=false;
			gTurno = (gTurno == null) ? gioco.getGiocatori().get(0) : passaggioTurno(gTurno);
			for (ListaNomiGiocatoriVirtuali n : ListaNomiGiocatoriVirtuali.values()) {
	            if (n.name().equalsIgnoreCase(gTurno.getNome())) {
	            	isVirtuale=true;
	            	VirtualeImpl vi=new VirtualeImpl();
	            	vi.mosseTurno(gTurno);
	            	break;
	            }
	        }
			if(!isVirtuale) {
           	 UmanoImpl ui=new UmanoImpl();
           	 ui.mosseTurno(gTurno);
            }
		}

	}

	public Giocatore passaggioTurno(Giocatore gTurno) {

		return gioco.getGiocatori().get((gioco.getGiocatori().indexOf(gTurno) + 1) % gioco.getGiocatori().size());

	}

	public boolean continuaGioco() {

		return (gioco.getGiocatori().size() > 1 ? true : false);

	}

	// Ottimizzare????????
	public void statoGioco() {

		System.out.println("");
		System.out.println("Stato del gioco: ");
		for (Giocatore elem : gioco.getGiocatori()) {
			System.out.print(elem);

			System.out.print(" - Proprietà: ");
			for (Proprietà prop : elem.getMyProprietà())
				System.out.print(prop.getNome() + " ");

			System.out.print(" - Stazioni: ");
			for (Stazioni prop : elem.getMyStazioni())
				System.out.print(prop.getNome() + " ");

			System.out.println(" - Servizi: ");
			for (Servizi prop : elem.getMyServizi())
				System.out.print(prop.getNome() + " ");
		}

	}

	public void finePartita() {

		System.out.print("");
		System.out.print("Il vincitore della partita è " + gioco.getGiocatori().get(0));

	}

	// Come lo facciamo?...
	public void fineTurno() {

	}

}
