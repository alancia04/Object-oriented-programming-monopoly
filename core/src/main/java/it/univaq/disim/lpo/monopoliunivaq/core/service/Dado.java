package it.univaq.disim.lpo.monopoliunivaq.core.service;

/**
 * Interfaccia per i metodi legati ai dadi.
 */
public interface Dado {
	
	/**
	 * Lancia un dado a 6 facce
	 * @return Risultato del lancio
	 */
	public int lancioDadi();
	
	/**
	 * Verifica se due lanci di dadi sono uguali
	 * @param a Primo lancio
	 * @param b Secondo lancio
	 * @return True se i due lanci sono uguali, falso altrimenti
	 */
	public boolean controllaDadi(int a, int b);

}
