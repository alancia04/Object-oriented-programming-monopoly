package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.CaselleProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaNomiGiocatoriVirtuali;
import it.univaq.disim.lpo.monopoliunivaq.core.service.SalvataggioFile;

public class GiocoImpl implements SalvataggioFile {

	// E' un po' cheattare, non so ancora bene come gestire dataModel e Impl

	private Gioco gioco;
	/**
	 * Istanza di TastieraSingleton per operazioni di input ecc.
	 */
	private TastieraSingleton tastiera;
	private boolean partitaCaricata;
	
	public GiocoImpl(Gioco g) {
		gioco = g;
		tastiera = TastieraSingleton.getIstanza();
		partitaCaricata = false;
	}

	public Gioco getGioco() {
		return gioco;
	}

	/**
	 * Inizializza la partita: prima chiede se si vuole iniziare una nuova partita o
	 * caricarne una esistente; nel primo caso, viene chiesto quanti sono i
	 * giocatori e quanti quelli virtuali, vengono ordinati in base a chi esegue il
	 * lancio di dadi maggiore e viene creato il Tabellone di gioco in modo dinamico
	 * in base al numero di giocatori
	 * 
	 * @param tabImplImplementazione del Tabellone
	 */
	public void iniziaPartita() {

		System.out.println("Benvenuto a MonopoliUnivaq!");

		System.out.println("Cosa vuoi fare?");
		List<String> list = new ArrayList<>();
		list.add("Inizia nuova partita");
		list.add("Carica partita");
		list.add("Abbandona");
		int m = TastieraSingleton.inputMultiplo(list);

		if (m == 0) {

			// Pulizia del log della partita precedente
			TastieraSingleton.svuotaLog();

			System.out.println("\nIn quanti giocate? (2-6)");
			int n = TastieraSingleton.prendiInput(2, 6);

			System.out.println("\nQuanti giocatori virtuali?");
			int v = TastieraSingleton.prendiInput(0, n);

			creaGiocatori(n, v);
			TastieraSingleton.aggiornaLog("\nLa partita è iniziata!\n");
			for (Giocatore elem : gioco.getGiocatori())
				System.out.println(elem);
			System.out.println("");

			TabelloneImpl ti = new TabelloneImpl();
			ti.creaTabellone(n, this);
			TastieraSingleton.aggiornaLog(gioco.getTabellone().toString());

			gioco.setGiocatori(ordinaGiocatori(gioco.getGiocatori()));
			TastieraSingleton.aggiornaLog("\nOrdine dei giocatori: ");
			for (Giocatore elem : gioco.getGiocatori())
				TastieraSingleton.aggiornaLog("\n" + elem.getNome());
		} else if (m == 1) {
			caricaPartita();
			partitaCaricata = true;

			System.out.println("Partita caricata!");
			System.out.println(gioco);
		} else { // if(m==2)
			System.out.println("Alla prossima!");
			return;
		}

		gioco();

	}

	/**
	 * Crea la lista di giocatori coinvolti nella partita. Per quelli umani richiede
	 * di inserire dei nomi su console, per quelli virtuali vengono presi dei nomi
	 * da una enum preimpostata
	 * 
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
			System.out.println("\nInserisci nome giocatore: ");
			gioco.getGiocatori().add(new Umano(tastiera.leggiStringa(), false));
		}

	}

	/**
	 * Data una lista di giocatori, ognuno lancia 2 dadi, chi esegue il lancio
	 * maggiore viene posizionato più in alto nella classifica. In caso di pareggio,
	 * i giocatori alla pari devono ritirare i dadi fin quando non si può
	 * determinare una classifica (il metodo viene richiamato in modo ricorsivo)
	 * 
	 * @param listaLista di giocatori da ordinare
	 * @return Lista di giocatori ordinata
	 */
	public static List<Giocatore> ordinaGiocatori(List<Giocatore> lista) {

		GiocatoreImpl gi = new GiocatoreImpl();
		System.out.println("\nLanciate i dadi per stabilire l'ordine. ");
		// Creazione della mappa per registrare i lanci e i giocatori
	    Map<Integer, List<Giocatore>> mappaLanci = new HashMap<>();

	    // Esecuzione dei lanci e popolamento della mappa
	    lista.forEach(elem -> {
	        int lancio1 = gi.lancioDadi();
	        int lancio2 = gi.lancioDadi();
	        int lancioS = lancio1 + lancio2;
	        System.out.println(String.format("Lancio di %s: %d, %d = %d", elem.getNome(), lancio1, lancio2, lancioS));

	        mappaLanci.computeIfAbsent(lancioS, k -> new ArrayList<>()).add(elem);
	    });

	    // Ordinamento dei lanci in ordine decrescente
	    List<Integer> lanciOrdinati = mappaLanci.keySet().stream()
	                                             .sorted(Comparator.reverseOrder())
	                                             .collect(Collectors.toList());

	    List<Giocatore> classifica = new ArrayList<>();

	    // Gestione dei pareggi
	    for (Integer lancio : lanciOrdinati) {
	        List<Giocatore> giocatoriConLancio = mappaLanci.get(lancio);
	        if (giocatoriConLancio.size() > 1) {
	            System.out.println("\nC'è stato un pareggio!");
	            classifica.addAll(ordinaGiocatori(giocatoriConLancio));
	        } else {
	            classifica.add(giocatoriConLancio.get(0));
	        }
	    }

	    return classifica;
	}

	// Magari da ottimizzare con generics (?)
	/**
	 * Gestisce la continuazione del gioco: la partita andrà avanti finché non
	 * rimarrà un solo giocatore in gioco; all'inizio di ogni nuovo turno viene
	 * selezionato il giocatore di turno in base alla classifica prima stilata,
	 * allora toccherà a lui giocare il proprio turno
	 * 
	 * @param tabImplementazione del Tabellone
	 */
	public void gioco() {

		GiocatoreImpl gi = new GiocatoreImpl();
		int indice = 0;
		while (continuaGioco()) {
			if (partitaCaricata) { //Se hai appena caricato una partita, rinizi da mosseTurno 
				partitaCaricata=false; // del giocatore che stava giocando
				System.out.println(String.format("\n- - - - - Turno di %s - - - - -", gioco.getGTurno().getNome()));
				GiocatoreImpl.getUmanoVirtualeImpl(gioco.getGTurno()).mosseTurno(gioco.getGTurno(), this);
			} else {
				gioco.setGTurno(
						(gioco.getGTurno() == null) ? gioco.getGiocatori().get(0) : passaggioTurno(indice));
				indice = gioco.getGiocatori().indexOf(gioco.getGTurno());
				TastieraSingleton
						.aggiornaLog(String.format("\n - - - - - Turno di %s - - - - - ", gioco.getGTurno().getNome()));
				gi.spostamento(gioco.getGTurno(), this);
			}
		}

		finePartita();


	}

	/**
	 * Restituisce il nuovo giocatore di turno
	 * 
	 * @param gTurnoGiocatore che ha appena concluso il turno
	 * @return Nuovo giocatore di turno
	 */
	public Giocatore passaggioTurno(int indice) {
		/*List<Giocatore> giocatori = gioco.getGiocatori();
	    int currentIndex = giocatori.indexOf(gTurno);
	    int startIndex = currentIndex;
	    do {
	        currentIndex = (currentIndex + 1) % giocatori.size();
	        Giocatore prossimoGiocatore = giocatori.get(currentIndex);
	    } while (currentIndex != startIndex);
	    
	 // Se tutti i giocatori sono in bancarotta
	    System.out.println("Tutti i giocatori sono in bancarotta");
	    throw new IllegalStateException("Tutti i giocatori sono in bancarotta");
	    */
	    
	    if(gioco.getGiocatori().contains(gioco.getGTurno()))
			return gioco.getGiocatori().get((indice + 1) % gioco.getGiocatori().size());
		else
			return gioco.getGiocatori().get(indice % gioco.getGiocatori().size());

	     
	}

	/**
	 * Gestisce la fine della partita
	 * 
	 * @return Vero se la partita deve continuare (se ci sono più giocatori in
	 *         partita), Falso altrimenti
	 */
	public boolean continuaGioco() {

		return (gioco.getGiocatori().size() > 1 ? true : false);

	}

	/**
	 * Restituisce il vincitore della partita
	 */
	public void finePartita() {

		System.out.print(String.format("\nIl vincitore della partita è %s", gioco.getGiocatori().get(0).getNome()));

	}

	// SalvataggioFile - DA AGGIUSTARE
	/**
	 * Permette di salvare la partita nello stato corrente in un nuovo file
	 */
	@Override
	public void salvaPartita() {
		System.out.println("\nScegli un nome per il tuo salvataggio");
		try {
			String nomeFile = TastieraSingleton.getIstanza().leggiStringa();
			FileOutputStream fos = new FileOutputStream(nomeFile);
			ObjectOutputStream oos = new ObjectOutputStream(fos);
			oos.writeObject(gioco);
			oos.close();
			System.out.println("\nSalvataggio in corso...");
			System.out.println("Partita salvata!");
		} catch (IOException e) {
			System.out.println("C'è stato un errore nel salvare la partita");
		}
	}

	/**
	 * Permette di caricare una partita da un file già esistente e continuarla da
	 * dove è stata salvata
	 */
	@Override
	public void caricaPartita() {
		boolean inputValido = false;
		System.out.println("\nScegli un salvataggio da caricare");
		while (!inputValido) {
			String nomeFile = tastiera.leggiStringa();
			try {
				FileInputStream fis = new FileInputStream(nomeFile);
				ObjectInputStream ois = new ObjectInputStream(fis);
				Gioco g = (Gioco) ois.readObject();
				ois.close();
				gioco = g;
				inputValido = true;
			} catch (ClassNotFoundException e) {
				System.out.println("Il file non è stato trovato");
			} catch (IOException e) {
				System.out.println("Inserisci un nome valido");
				System.out.println(e.fillInStackTrace());
			}

		}

	}
	
	public <T extends CaselleProprietà> Giocatore trovaProprietario(T proprietà) {
	    for (Giocatore giocatore : this.gioco.getGiocatori()) {
	    	if (giocatore.getMyProprietà().contains(proprietà) ||
    	            giocatore.getMyStazioni().contains(proprietà) ||
    	            giocatore.getMyServizi().contains(proprietà)) {
    	            return giocatore; // Restituisce il proprietario della proprietà
    	        }
    	    }
	    return null; // Se nessun giocatore possiede la proprietà
	}
	
	/**
     * Questo metodo controlla la posizione del giocatore sul tabellone e restituisce
     * la casella corrispondente.
     * @param g Giocatore di cui controllare la posizione
     * @return La casella sulla quale si trova il giocatore
     */
    public CaselleProprietà controllaPosizione(Giocatore g) {
        int posizione = g.getPosizione();
        return (CaselleProprietà) this.getGioco().getTabellone().getCorrispondenza().get(posizione);
    }
}
