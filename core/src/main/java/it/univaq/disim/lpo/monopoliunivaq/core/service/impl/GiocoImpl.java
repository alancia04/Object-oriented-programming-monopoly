package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.TabelloneSingleton;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Colorato;
import it.univaq.disim.lpo.monopoliunivaq.core.service.FileErratoException;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocoService;

/**
 * Implementazione della logica di gioco generale per il MonopoliUnivaq.
 * 
 */
public class GiocoImpl implements GiocoService {
	
	/**
	 * Istanza di TastieraSingleton per operazioni di input ecc.
	 */
	private TerminaleSingleton tastiera;
	
	 /**
     * Indica se una partita è stata caricata.
     */
	private boolean partitaCaricata;
	
	/**
     * Costruttore di GiocoImpl. Inizializza la tastiera e la partita caricata.
     */
	public GiocoImpl() {
		tastiera = TerminaleSingleton.getIstanza();
		partitaCaricata = false;
	}

	/**
	 * Inizializza la partita: prima chiede se si vuole iniziare una nuova partita o
	 * caricarne una esistente; nel primo caso, viene chiesto quanti sono i
	 * giocatori e quanti quelli virtuali, vengono ordinati in base a chi esegue il
	 * lancio di dadi maggiore e viene creato il Tabellone di gioco in modo dinamico
	 * in base al numero di giocatori. Viene anche verificato che i file necessari
	 * siano completi. 
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void iniziaPartita(Gioco gioco) {

		TerminaleSingleton.aCapo();
		System.out.println("\n" + Colorato.BIANCO + " - Benvenuto a MonopoliUnivaq! - " + Colorato.RESET);

		System.out.print("Cosa vuoi fare?");
		List<String> list = new ArrayList<>();
		list.add("Inizia nuova partita");
		list.add("Carica partita");
		list.add("Abbandona");
		int m = TerminaleSingleton.inputMultiplo(list);

		if (m == 0) {

			TerminaleSingleton.svuotaLog();

			System.out.println("In quanti giocate? (2-6)");
			int n = TerminaleSingleton.prendiInput(2, 6);

			System.out.println("Quanti giocatori virtuali?");
			int v = TerminaleSingleton.prendiInput(0, n);
			
			try {
				CaricatoreLista.testFile(n, v);
			} catch (FileErratoException e) {
				System.out.println(e.getMessage());
				return;
			}

			creaGiocatori(n, v, gioco);
			TerminaleSingleton.longSleep();
			TerminaleSingleton.aggiornaLog("\nLa partita è iniziata!\n");
			TerminaleSingleton.longSleep();

			TabelloneImpl ti = new TabelloneImpl();
			ti.creaTabellone(n, gioco);
			TerminaleSingleton.aggiornaLog(ti.stampaTabellone(gioco));
			TerminaleSingleton.longSleep();

			gioco.setGiocatori(ordinaGiocatori(gioco.getGiocatori()));
			TerminaleSingleton.longSleep();
			TerminaleSingleton.aggiornaLog("\nOrdine dei giocatori: ");
			TerminaleSingleton.longSleep();
			for (Giocatore elem : gioco.getGiocatori()) {
				TerminaleSingleton.aggiornaLog("\n" + elem.getNome());
				TerminaleSingleton.shortSleep();
			}
			TerminaleSingleton.longSleep();
		} else if (m == 1) {
			gioco = caricaPartita();
			TabelloneSingleton.getIstanza().setIstanza(gioco.getTabellone());
			partitaCaricata = true;

			System.out.println("Partita caricata!");
			TerminaleSingleton.longSleep();
			System.out.println(gioco);
		} else { // if(m==2)
			System.out.println("Alla prossima!");
			TerminaleSingleton.svuotaLog();
			return;
		}
		
		System.out.println("\n\nPremi INVIO per iniziare");
		TerminaleSingleton.enter();
		partita(gioco);

	}

	/**
	 * Crea la lista dei giocatori coinvolti nella partita.
	 * <p>
	 * Questo metodo gestisce la creazione dei giocatori, sia umani che virtuali. 
	 * I nomi dei giocatori virtuali vengono selezionati da un file predefinito 
	 * e ogni giocatore riceve una pedina unica.
	 * </p>
	 * <p>
	 * I nomi dei giocatori umani devono essere unici. Se un nome è già in uso, 
	 * verrà richiesta l'inserimento di un nuovo nome. Inoltre, se un giocatore umano 
	 * sceglie un nome già assegnato a un bot, il bot sarà sostituito con il successivo 
	 * disponibile nella lista dei bot.
	 * </p>
	 *
	 * @param n 	Il numero totale di giocatori.
	 * @param v 	Il numero di giocatori virtuali da includere nella partita.
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void creaGiocatori(int n, int v, Gioco gioco) {
	    List<String> listaPedine = CaricatoreLista.caricaPedine();
	    Set<String> nomiGiocatori = new HashSet<>(); // Set per tenere traccia dei nomi già usati
	    UniformRandomProvider rng = RandomSource.MWC_256.create();

	    // Carica i nomi dei bot da file
	    List<String> nomiGiocatoriVirtuali = CaricatoreLista.caricaGiocatoriVirtuali(); 

	    // Lista dei nomi bot disponibili
	    List<String> nomiBotDisponibili = new ArrayList<>(nomiGiocatoriVirtuali);

	    // Giocatori umani
	    for (int i = 0; i < n - v; i++) {
	        String nome;
	        boolean nomeValido = false;

	        // Ciclo per richiedere un nome valido (non duplicato)
	        do {
	            System.out.println("Inserisci nome giocatore: ");
	            nome = tastiera.leggiStringa();

	            if (nomiGiocatori.contains(nome)) {
	                System.out.println("Il nome è già stato preso, per favore scegline un altro.");
	            } else {
	                nomeValido = true;
	            }
	        } while (!nomeValido);

	        System.out.print("Scegli una pedina: ");
	        String p = listaPedine.get(TerminaleSingleton.inputMultiplo(listaPedine));
	        listaPedine.remove(p);

	        // Aggiungi il giocatore umano al gioco
	        gioco.getGiocatori().add(new Umano(nome, false, p));
	        nomiGiocatori.add(nome); 

	        // Rimuovi il nome riservato dalla lista dei bot, se presente
	        nomiBotDisponibili.remove(nome);
	        System.out.println(String.format("Il giocatore %s ha scelto la pedina: %s", nome, p)); 
	        TerminaleSingleton.longSleep();
	    }

	    // Assegna ai bot delle pedine random tra quelle rimaste
	    for (int i = 0; i < v; i++) {
	        // Seleziona un nome bot in maniera casuale dalla lista
	        int randomIndex = rng.nextInt(nomiBotDisponibili.size());
	        String nomeBot = nomiBotDisponibili.get(randomIndex);
	        // Seleziona una pedina casuale dalla lista
	        int randomPedinaIndex = rng.nextInt(listaPedine.size());
	        String pedinaBot = listaPedine.get(randomPedinaIndex);
	        // Aggiungi il bot al gioco
	        gioco.getGiocatori().add(new Virtuale(nomeBot, true, pedinaBot));
	        listaPedine.remove(pedinaBot);
	        System.out.println(String.format("Il bot %s ha scelto la pedina: %s", nomeBot, pedinaBot));
	        TerminaleSingleton.shortSleep();
	        // Aggiungi il nome del bot ai nomi già usati
	        nomiGiocatori.add(nomeBot); 
	        nomiBotDisponibili.remove(nomeBot); // Rimuove il nome dalla lista dei bot disponibili
	    }
	}

	/**
	 * Data una lista di giocatori, ognuno lancia 2 dadi, chi esegue il lancio
	 * maggiore viene posizionato più in alto nella classifica. In caso di pareggio,
	 * i giocatori alla pari devono ritirare i dadi fin quando non si può
	 * determinare una classifica parziale da rinserire nella classifica totale
	 * (il metodo viene richiamato in modo ricorsivo).
	 * 
	 * @param lista Lista di giocatori da ordinare.
	 * @return Lista di giocatori ordinata.
	 */
	public static List<Giocatore> ordinaGiocatori(List<Giocatore> lista) {

		TabelloneImpl ti = new TabelloneImpl();
		System.out.println("\nLanciate i dadi per stabilire l'ordine. ");
		TerminaleSingleton.longSleep();
		// Creazione della mappa per registrare i lanci e i giocatori
		Map<Integer, List<Giocatore>> mappaLanci = new HashMap<>();

		// Esecuzione dei lanci e popolamento della mappa
		lista.forEach(elem -> {
			int lancio1 = ti.lancioDadi();
			int lancio2 = ti.lancioDadi();
			int lancioS = lancio1 + lancio2;
			TerminaleSingleton.shortSleep();
			System.out.println(String.format("Lancio di %s: %d, %d = %d", elem.getNome(), lancio1, lancio2, lancioS));

			// inserisce in mappaLanci la value di lancioS
			mappaLanci.computeIfAbsent(lancioS, k -> new ArrayList<>()).add(elem);
		});
		TerminaleSingleton.longSleep();

		// Ordinamento dei lanci in ordine decrescente
		List<Integer> lanciOrdinati = mappaLanci.keySet().stream().sorted(Comparator.reverseOrder())
				.collect(Collectors.toList());

		List<Giocatore> classifica = new ArrayList<>();

		// Gestione dei pareggi
		for (Integer lancio : lanciOrdinati) {
			List<Giocatore> giocatoriConLancio = mappaLanci.get(lancio);
			if (giocatoriConLancio.size() > 1) {
				System.out.println("\nC'è stato un pareggio!");
				TerminaleSingleton.longSleep();
				classifica.addAll(ordinaGiocatori(giocatoriConLancio));
			} else {
				classifica.add(giocatoriConLancio.get(0));
			}
		}

		return classifica;
	}

	/**
	 * Gestisce la continuazione della partita, facendo avanzare il gioco 
	 * fino quado non rimarrà un solo giocatore.
	 * <p> 
	 * All'inizio di ogni nuovo turno, viene selezionato il giocatore di turno, 
	 * tramite il metodo "ordinaGiocatori" che lancerà i dadi e si sposterà sul tabellone.
	 * Se la partita è stata caricata, il giocatore di turno è l'ultimo ad aver giocato
	 * nel salvataggio. 
	 * </p>
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void partita(Gioco gioco) {

		int indice = 0;
		while (continuaGioco(gioco)) {
			TerminaleSingleton.aCapo();
			if (partitaCaricata) { // Se hai appena caricato una partita, rinizi da mosseTurno
				partitaCaricata = false; // del giocatore che stava giocando
				String spazi = (gioco.getGTurno().getPedina().toString() + " ").repeat(5);
				System.out.println(String.format("\n\n %sTurno di %s %s", spazi, gioco.getGTurno().getNome(), spazi));
				TerminaleSingleton.longSleep();
				GiocatoreServiceFactory.getGiocatoreService(gioco.getGTurno().getClass()).mosseTurno(gioco.getGTurno(), gioco);
			} else {
				gioco.setGTurno((gioco.getGTurno() == null) ? gioco.getGiocatori().get(0) : passaggioTurno(indice, gioco));
				indice = gioco.getGiocatori().indexOf(gioco.getGTurno());
				String spazi = (gioco.getGTurno().getPedina().toString() + " ").repeat(5);
				TerminaleSingleton
						.aggiornaLog(String.format("\n\n %sTurno di %s %s", spazi, gioco.getGTurno().getNome(), spazi));
				TerminaleSingleton.longSleep();
				GiocatoreService gi = GiocatoreServiceFactory.getGiocatoreService(gioco.getGTurno().getClass());
				gi.spostamento(gioco.getGTurno(), gioco);
			}
		}

		finePartita(gioco);

	}

	/**
	 * Restituisce il nuovo giocatore di turno in base all'ordine stabilito a inizio partita.
	 * 
	 * @param indice	L'indice del giocatore di tunrno.
	 * @param gioco 	L'istanza del gioco corrente.
	 * @return Il giocatore che diventa di turno.
	 */

	public Giocatore passaggioTurno(int indice, Gioco gioco) {

		if (gioco.getGiocatori().contains(gioco.getGTurno()))
			return gioco.getGiocatori().get((indice + 1) % gioco.getGiocatori().size());
		else
			return gioco.getGiocatori().get(indice % gioco.getGiocatori().size());

	}

	/**
	 * Verifica se la partita può continuare in base al numero di giocatori.
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 * @return True se la partita deve continuare (se ci sono più giocatori in
	 *         partita), false altrimenti.
	 */
	public boolean continuaGioco(Gioco gioco) {

		return (gioco.getGiocatori().size() > 1 ? true : false);

	}

	/**
	 * Gestisce la conclusione della partita e determina il vincitore.
	 * <p>
	 * Questo metodo raccoglie e visualizza i colori ANSI delle proprietà, delle
	 * stazioni e dei servizi posseduti dal giocatore vincitore. Ogni colore è
	 * rappresentato da un simbolo e viene visualizzato insieme al messaggio di fine
	 * partita.
	 * </p>
	 * <p>
	 * Dopo aver mostrato il vincitore, il metodo chiede all'utente se desidera
	 * iniziare una nuova partita o terminare il gioco. Se l'utente sceglie di
	 * iniziare una nuova partita, il tabellone viene ripristinato per consentire
	 * una nuova sessione di gioco.
	 * </p>
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void finePartita(Gioco gioco) {
		// Recupera il primo giocatore come vincitore
		Giocatore vincitore = gioco.getGiocatori().get(0);
		List<String> coloriUsati = new ArrayList<>();
		StringBuilder messaggio = new StringBuilder("\n\n");
		GiocatoreService gI = GiocatoreServiceFactory.getGiocatoreService(vincitore.getClass());
		
		// Recupera i colori ANSI delle proprietà del giocatore vincitore
		for (Proprieta proprietà : gI.getMyProprieta(vincitore)) {
			String ansiColor = proprietà.getColore();
			if (!coloriUsati.contains(ansiColor)) {
				messaggio.append(ansiColor).append(" < ").append(Colorato.RESET);
				coloriUsati.add(ansiColor);
			}
		}

		// Recupera i colori ANSI delle stazioni del giocatore vincitore
		if(!gI.getMyServizi(vincitore).isEmpty()) {
			String ansiColor = Colorato.NERO_CHIARO;
			messaggio.append(ansiColor).append(" < ").append(Colorato.RESET);
			coloriUsati.add(ansiColor);
		}
			
		
		if(!gI.getMyServizi(vincitore).isEmpty()) {
			String ansiColor = Colorato.BLU;
			messaggio.append(ansiColor).append(" < ").append(Colorato.RESET);
			coloriUsati.add(ansiColor);
		}

		// Visualizza il nome del vincitore
		messaggio.append(
				String.format(Colorato.BIANCO + " < < < Il vincitore della partita è %s > > > " + Colorato.RESET,
						gioco.getGiocatori().get(0).getNome()));

		// Aggiunge i colori usati in ordine inverso
		for (int i = coloriUsati.size() - 1; i >= 0; i--) {
			messaggio.append(coloriUsati.get(i)).append(" > ").append(Colorato.RESET);
		}

		TerminaleSingleton.aggiornaLog(messaggio.toString());
		TerminaleSingleton.longSleep();
		TerminaleSingleton.svuotaLog();
		System.out.println("\nVuoi iniziare una nuova partita?\n0: Sì \n1: No");

		int scelta = TerminaleSingleton.prendiInput(0, 1);
		if (scelta == 0) {
			// Ripristina il tabellone per creare una nuova partita
			gioco.getTabellone().setIstanza(null);
			Gioco nuovoGioco = new Gioco();
			iniziaPartita(nuovoGioco); // Inizia una nuova partita
		} else {
			System.out.println("\nGrazie per aver giocato a MonopoliUnivaq!");
		}
	}

	/**
	 * Metodo richiamato alla fine di ogni turno di un giocatore virtuale, tramite
	 * cui è possibile controllare lo stato della partita, leggere il file di log e
	 * salvare la partita in corso. 
	 * <p>
	 * Questo metodo è stato aggiunto anche per evitare che, 
	 * in una partita di soli giocatori virtuali, questi andassero troppo
	 * velocemente con le loro mosse, rendendo la partita impossibile da seguire.
	 * </p>
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 */
	public void cooldown(Gioco gioco) {
		List<String> list = new ArrayList<>();
		list.add("Visualizzare lo stato di un giocatore");
		list.add("Visualizzare lo stato della partita");
		list.add("Salvare la partita");
		list.add("Leggere il log della partita");
		list.add("Avanti");
		int scelta = TerminaleSingleton.inputMultiplo(list);

		switch (scelta) {
		case 0: { // Visualizza giocatore
			System.out.println("Quale giocatore vuoi visualizzare?");
			list.clear();
			list = gioco.getGiocatori().stream().map(Giocatore::getNome).collect(Collectors.toList());
			int n = TerminaleSingleton.inputMultiplo(list);
			Giocatore view = gioco.getGiocatori().get(n);
			
			TerminaleSingleton.aCapo();
			System.out.println("\n" + (" -").repeat(20));
			System.out.println(view); // Stampa tutto tramite toString
			System.out.println("\n" + (" -").repeat(20));
			break;
		}
		case 1: { // Visualizza stato partita
			TerminaleSingleton.aCapo();
			statoGioco(gioco);
			break;
		}
		case 2: { // Salva partita
			salvaPartita(gioco);
			break;
		}
		case 3: { // Leggi log
			TerminaleSingleton.aCapo();
			TerminaleSingleton.leggiLog(gioco.getLog());
			break;
		}
		case 4: { // Prosegui con il turno del virtuale
			return;
		}
		}
		cooldown(gioco);
	}

	/**
	 * Visualizza lo stato attuale del gioco.
	 * 
	 * @param gioco L'istanza del gioco corrente.
	 */
	public void statoGioco(Gioco gioco) {

		StringBuilder sb = new StringBuilder();
		TabelloneImpl ti = new TabelloneImpl();
		sb.append("\n- - - - - - - - - - - - - - - - - - - - -");
		sb.append("\n" + gioco);
		sb.append("\n" + ti.stampaTabellone(gioco));
		sb.append("\n- - - - - - - - - - - - - - - - - - - - -");
		System.out.println(sb);

	}

	// SalvataggioFile

	/**
	 * Permette di salvare la partita nello stato corrente in un nuovo file.
	 * 
	 * @param gioco	L'istanza del gioco corrente.
	 */
	@Override
	public void salvaPartita(Gioco gioco) {
		System.out.println("\nScegli un nome per il tuo salvataggio");
		try {
			String nomeFile = TerminaleSingleton.getIstanza().leggiStringa();
			FileOutputStream fos = new FileOutputStream(nomeFile);
			ObjectOutputStream oos = new ObjectOutputStream(fos);
			oos.writeObject(gioco);
			oos.close();
			System.out.println("\nSalvataggio in corso...");
			TerminaleSingleton.longSleep();
			System.out.println("Partita salvata!");
			TerminaleSingleton.longSleep();
		} catch (IOException e) {
			System.out.println("C'è stato un errore nel salvare la partita");
			TerminaleSingleton.longSleep();
		}
	}

	/**
	 * Permette di caricare una partita da un file già esistente e continuarla da
	 * dove è stata salvata; bisogna inserire il nome corretto del salvataggio. 
	 * 
	 * @return L'istanza del gioco che è stata caricata.
	 */
	@Override
	public Gioco caricaPartita() {
		Gioco giocoCaricato = null;
		boolean inputValido = false;
		System.out.println("\nInserisci il nome di un salvataggio da caricare");
		while (!inputValido) {
			String nomeFile = tastiera.leggiStringa();
			try {
				FileInputStream fis = new FileInputStream(nomeFile);
				ObjectInputStream ois = new ObjectInputStream(fis);
				giocoCaricato = (Gioco) ois.readObject();
				ois.close();
				inputValido = true;
			} catch (ClassNotFoundException e) {
				System.out.println("Il file non è stato trovato");
				TerminaleSingleton.longSleep();
			} catch (IOException e) {
				System.out.println("Inserisci un nome valido");
				TerminaleSingleton.shortSleep();
			}

		}
		return giocoCaricato;

	}

}
