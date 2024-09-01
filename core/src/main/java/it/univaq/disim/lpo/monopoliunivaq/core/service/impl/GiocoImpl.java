package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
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
import it.univaq.disim.lpo.monopoliunivaq.core.service.SalvataggioFile;

public class GiocoImpl implements SalvataggioFile{

	// E' un po' cheattare, non so ancora bene come gestire dataModel e Impl
	
	private Gioco gioco;
	/**
	 * Istanza di TastieraSingleton per operazioni di input ecc.
	 */
	private TastieraSingleton tastiera;

	public GiocoImpl(Gioco g) {
		gioco = g;
		tastiera = TastieraSingleton.getIstanza();
	}

	/**
	 * Inizializza la partita: prima chiede se si vuole iniziare una nuova
	 * partita o caricarne una esistente; nel primo caso, viene chiesto
	 * quanti sono i giocatori e quanti quelli virtuali, vengono ordinati
	 * in base a chi esegue il lancio di dadi maggiore e viene creato
	 * il Tabellone di gioco in modo dinamico in base al numero di giocatori
	 * @param tabImplImplementazione del Tabellone
	 */
	public void iniziaPartita(TabelloneImpl tabImpl) {

		System.out.println("Benvenuto a MonopoliUnivaq!");

		System.out.println("Cosa vuoi fare?");
		System.out.println("0: Inizia nuova partita");
		System.out.println("1: Carica partita");
		System.out.println("2: Abbandona");
		int m = TastieraSingleton.prendiInput(0, 2);
		if (m == 0) {

			// Pulizia del log della partita precedente
			TastieraSingleton.svuotaLog();
			
			System.out.println("\nIn quanti giocate? (2-6)");
			int n = TastieraSingleton.prendiInput(2, 6);

			System.out.println("Quanti giocatori virtuali?");
			int v = TastieraSingleton.prendiInput(0, n);

			TastieraSingleton.aggiornaLog("La partita è iniziata!\n");
			creaGiocatori(n, v);
			for (Giocatore elem : gioco.getGiocatori())
				System.out.println(elem);
			System.out.println("");

			tabImpl.creaTabellone(n);
			TastieraSingleton.aggiornaLog("Tabellone: ");
			TastieraSingleton.aggiornaLog(gioco.getTabellone().toString() + "\n");

			ImprevistiImpl ii = new ImprevistiImpl();
			ii.creaMazzo(tabImpl, gioco);
			ProbabilitàImpl pi = new ProbabilitàImpl();
			pi.creaMazzo(tabImpl, gioco);

			gioco.setGiocatori(ordinaGiocatori(gioco.getGiocatori()));
			TastieraSingleton.aggiornaLog("\nOrdine dei giocatori: ");
			for (Giocatore elem : gioco.getGiocatori())
				TastieraSingleton.aggiornaLog("\n" + elem.getNome());

			// TEST PER SALVA------------------------------------------
			/*
			 * System.out.println("\nScegli un nome per il tuo salvataggio"); try { String
			 * nomeFile = TastieraSingleton.getIstanza().leggiStringa(); salvaPartita(gioco,
			 * nomeFile); } catch (ClassNotFoundException | CloneNotSupportedException |
			 * IOException e) {
			 * System.out.println("C'è stato un errore nel salvare la partita");
			 * e.printStackTrace(); } System.out.println("\nSalvataggio in corso...");
			 * System.out.println("Partita salvata!");
			 */
			// ------------------------------------------------------------

		} else if (m == 1) {

			boolean inputValido = false;
			System.out.println("\nScegli un salvataggio da caricare");
			while (!inputValido) {
				String nomeFile = tastiera.leggiStringa();
				try {
					gioco = caricaPartita(nomeFile);
					inputValido = true;
				} catch (ClassNotFoundException e) {
					System.out.println("Il file non è stato trovato");
				} catch (CloneNotSupportedException e) {
					System.out.println("C'è stato un errore nel caricare la partita");
				} catch (IOException e) {
					System.out.println("Inserisci un nome valido");
					e.printStackTrace();
				}
			}

			System.out.println("Partita caricata!");
			for (Giocatore elem : gioco.getGiocatori())
				System.out.println(elem.getNome() + "\n");

			System.out.println(gioco.getTabellone().getCorrispondenza());

		} else { // if(m==2)
			System.out.println("Alla prossima!");
			return;
		}

		gioco(tabImpl);

	}

	/**
	 * Crea la lista di giocatori coinvolti nella partita. Per quelli umani
	 * richiede di inserire dei nomi su console, per quelli virtuali vengono
	 * presi dei nomi da una enum preimpostata
	 * @param nNumero di giocatori totale
	 * @param vNumero di giocatori virtuali
	 */
	public void creaGiocatori(int n, int v) {

		int c = 0;
		for (int i = 0; i < v; i++) {
			gioco.getGiocatori().add(new Virtuale(ListaNomiGiocatoriVirtuali.values()[c].name(), true));
			c++;
		}

		for (int i = 0; i < n - v; i++) {
			System.out.println("Inserisci nome giocatore: ");
			gioco.getGiocatori().add(new Umano(tastiera.leggiStringa(), false));
		}

	}

	// CAMBIA E USA GLI STREAM PER ORDINARE LA LISTA
	/**
	 * Data una lista di giocatori, ognuno lancia 2 dadi, chi esegue il lancio
	 * maggiore viene posizionato più in alto nella classifica. In caso di
	 * pareggio, i giocatori alla pari devono ritirare i dadi fin quando
	 * non si può determinare una classifica (il metodo viene richiamato
	 * in modo ricorsivo)
	 * @param listaLista di giocatori da ordinare
	 * @return Lista di giocatori ordinata
	 */
	public static List<Giocatore> ordinaGiocatori(List<Giocatore> lista) {

		GiocatoreImpl gi = new GiocatoreImpl();
		System.out.println("\nLanciate i dadi per stabilire l'ordine. ");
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

	// Magari da ottimizzare con generics (?)
	/**
	 * Gestisce la continuazione del gioco: la partita andrà avanti finché
	 * non rimarrà un solo giocatore in gioco; all'inizio di ogni nuovo
	 * turno viene selezionato il giocatore di turno in base alla classifica
	 * prima stilata, allora toccherà a lui giocare il proprio turno
	 * @param tabImplementazione del Tabellone
	 */
	public void gioco(TabelloneImpl tab) {

		GiocatoreImpl gi = new GiocatoreImpl();
		while (continuaGioco()) {
			gioco.setGTurno(
					(gioco.getGTurno() == null) ? gioco.getGiocatori().get(0) : passaggioTurno(gioco.getGTurno()));
			TastieraSingleton.aggiornaLog("\n- - - - - Turno di "+gioco.getGTurno().getNome()+" - - - - -");
			gi.spostamento(gioco.getGTurno(), tab, gioco);
		}

		finePartita();

	}

	/**
	 * Restituisce il nuovo giocatore di turno
	 * @param gTurnoGiocatore che ha appena concluso il turno
	 * @return Nuovo giocatore di turno
	 */
	public Giocatore passaggioTurno(Giocatore gTurno) {

		return gioco.getGiocatori().get((gioco.getGiocatori().indexOf(gTurno) + 1) % gioco.getGiocatori().size());

	}

	/**
	 * Gestisce la fine della partita
	 * @return Vero se la partita deve continuare (se ci sono più giocatori in 
	 * partita), Falso altrimenti
	 */
	public boolean continuaGioco() {

		return (gioco.getGiocatori().size() > 1 ? true : false);

	}

	// Ottimizzare????????
	/**
	 * Restituisce lo stato corrente della partita, visualizzando tutti i
	 * giocatori con i propri soldi, la posizione e le proprietà possedute
	 */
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

	/**
	 * Restituisce il vincitore della partita
	 */
	public void finePartita() {

		System.out.print("\nIl vincitore della partita è " + gioco.getGiocatori().get(0).getNome());

	}

	// Come lo facciamo?...
	public void fineTurno() {

	}

	// SalvataggioFile - DA AGGIUSTARE
	/**
	 * Permette di salvare la partita nello stato corrente in un nuovo file
	 */
	@Override
	public void salvaPartita(Gioco g, String nomeFile)
			throws CloneNotSupportedException, IOException, ClassNotFoundException {
		FileOutputStream fos = new FileOutputStream(nomeFile);
		ObjectOutputStream oos = new ObjectOutputStream(fos);
		oos.writeObject(g);
		oos.close();
	}

	/*
	 * PER RICHIAMARE SALVAPARTITA (IN MOSSE DI UMANOIMPL)
	 * System.out.println("\nScegli un nome per il tuo salvataggio"); try { String
	 * nomeFile = TastieraSingleton.getIstanza().leggiStringa(); salvaPartita(gioco,
	 * nomeFile); } catch (ClassNotFoundException | CloneNotSupportedException |
	 * IOException e) {
	 * System.out.println("C'è stato un errore nel salvare la partita"); }
	 * System.out.println("\nSalvataggio in corso...");
	 * System.out.println("Partita salvata!");
	 */

	/**
	 * Permette di caricare una partita da un file già esistente e continuarla
	 * da dove è stata salvata
	 */
	@Override
	public Gioco caricaPartita(String nomeFile) throws CloneNotSupportedException, IOException, ClassNotFoundException {
		FileInputStream fis = new FileInputStream(nomeFile);
		ObjectInputStream ois = new ObjectInputStream(fis);
		Gioco g = (Gioco) ois.readObject();
		ois.close();
		return g;
	}

}
