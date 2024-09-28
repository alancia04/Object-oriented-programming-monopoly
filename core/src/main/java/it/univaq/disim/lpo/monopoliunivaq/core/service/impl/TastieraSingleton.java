package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Classe per gestire operazioni di input/output e lettura/scrittura del file di
 * log
 */
public class TastieraSingleton {

	/**
	 * Unica istanza della Tastiera (tramite pattern Singleton)
	 */
	private static TastieraSingleton istanza;
	private Scanner keyboard = new Scanner(System.in);

	private TastieraSingleton() {
	}

	/**
	 * Se TastieraSingleton non è stato ancora istanziato, crea una nuova istanza,
	 * altrimenti restituisce quella già creata
	 * 
	 * @return La sola istanza di TastieraSingleton
	 */
	public static TastieraSingleton getIstanza() {
		if (istanza == null)
			istanza = new TastieraSingleton();
		return istanza;
	}

	public Scanner getScanner() {
		return keyboard;
	}

	/*
	 * public void disposeScanner() { scanner.close(); }
	 * 
	 * @Override public void close() throws IOException { scanner.close(); }
	 */

	/**
	 * Legge un Integer da console
	 * 
	 * @return L'Integer letto
	 */
	public Integer leggiInteger() {
		return keyboard.nextInt();
	}

	/**
	 * Legge una stringa da console
	 * 
	 * @return La stringa letta
	 */
	public String leggiStringa() {
		return keyboard.next();
	}

	/**
	 * Dato un minimo e un massimo, prende in input un Integer valido
	 * nell'intervallo definito; se l'input non è valido, viene chiesto di
	 * reinserire un altro valore (gstione tramite eccezioni)
	 * 
	 * @param i
	 * @param minMinimo  dell'intervallo
	 * @param maxMassimo dell'intervallo
	 * @return L'Integer preso correttamente
	 */
	public static int prendiInput(int min, int max) {
		int n = 0;
		boolean inputValido = false;

		while (!inputValido) {
			try {
				n = istanza.leggiInteger();
				if (n < min || n > max)
					throw new IllegalArgumentException();
				inputValido = true; // Se il numero è valido, esci dal ciclo
			} catch (IllegalArgumentException e) {
				System.out.println("Numero non valido");
			} catch (InputMismatchException e) {
				System.out.println("Inserisci un numero valido.");
				istanza.getScanner().next(); // Consuma l'input non valido
			}
		}
		return n;
	}

	public static <T> int inputMultiplo(List<T> lista) {
		System.out.println("\n\n - Scegli un numero corrispondente ad una scelta - ");
		int cont = 0;
		for (T elem : lista)
			System.out.println(cont++ + ": " + elem);
		int n = prendiInput(0, cont - 1);

		return n;
	}

	// Gestione log di gioco

	/**
	 * Mette in output su console messaggio e lo scrive in una nuova riga nel file
	 * log.txt
	 * 
	 * @param messaggioStringa da scrivere nel log
	 */
	public static void aggiornaLog(String messaggio) {
		try {
			System.out.print(messaggio);
			FileWriter myWriter = new FileWriter("log.txt", true);
			myWriter.write(messaggio);
			myWriter.close();
		} catch (IOException e) {
			System.out.println("Errore nel log. ");
		}
	}

	/**
	 * Legge il file di log della partita in corso
	 */
	public static void leggiLog(File log) {
		System.out.println("\n\nEcco il log della partita in corso. ");
		System.out.println(" % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % ");
		try {
			Scanner myReader = new Scanner(log);
			while (myReader.hasNextLine()) {
				String data = myReader.nextLine();
				System.out.println(data);
			}
			myReader.close();
		} catch (IOException e) {
			System.out.println("Errore nella lettura del log. ");
		}
		System.out.println(" % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % % ");
		System.out.println("Fine del log");
	}

	/**
	 * Svuota il file di log quando viene iniziata una nuova partita
	 */
	public static void svuotaLog() {
		try {
			FileWriter myWriter = new FileWriter("log.txt");
			myWriter.close();
		} catch (IOException e) {
			System.out.println("Errore durante la creazione del log.");
		}
	}

}
