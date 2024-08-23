package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import java.util.InputMismatchException;
import java.util.Scanner;

public class TastieraSingleton {
	
	private static TastieraSingleton istanza;
	private Scanner keyboard = new Scanner(System.in);
	
	private TastieraSingleton() {}

	public static TastieraSingleton getIstanza() {
		if (istanza == null)
			istanza = new TastieraSingleton();
		return istanza;
	}

	public Scanner getScanner() {
		return keyboard;
	}

	/*public void disposeScanner() {
		scanner.close();
	}

	@Override
	public void close() throws IOException {
		scanner.close();	
	}*/
	
	public Integer leggiInteger(){
		return keyboard.nextInt();
	}
	
	public String leggiStringa(){
		return keyboard.next();
	}
	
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

}
