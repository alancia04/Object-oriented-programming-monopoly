package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Classe astratta che definisce costanti di colore per la personalizzazione
 * dell'output nel terminale.
 * <p>
 * Fornisce una serie di colori ANSI per il testo, utilizzati in output
 * per distinguere caselle quali Proprietà, Servizi e Stazioni.
 * </p>
 * 
 */
public abstract class Colorato {
	
	/**
	 * Costruttore predefinito della classe Colorato.
     * <p>
     * Inserito esclusivamente per Javadoc. 
     * Non ha parametri.
     * </p>
     * 
	 */
	public Colorato(){
		
	}
	
	//Modificati i colori in base alle esigenze del terminale 
	
	/**
	 * Stringa del colore Rosso.
	 */
	public static final String ROSSO = "\u001B[31m";
	
	/**
	 * Stringa del colore Rosso chiaro.
	 */
	public static final String ROSSO_CHIARO = "\u001B[91m";
	
	/**
	 * Stringa del colore Verde.
	 */
	public static final String VERDE = "\u001B[32m";
	
	/**
	 * Stringa del colore Verde chiaro.
	 */
	public static final String VERDE_CHIARO = "\u001B[92m";
	
	/**
	 * Stringa del colore Giallo.
	 */
	public static final String GIALLO = "\u001B[33m";
	
	/**
	 * Stringa del colore Giallo chiaro.
	 */
	public static final String GIALLO_CHIARO = "\u001B[93m";
	
	/**
	 * Stringa del colore Blu.
	 */
	public static final String BLU = "\u001B[34m";
	
	/**
	 * Stringa del colore Blu chiaro.
	 */
	public static final String BLU_CHIARO = "\u001B[94m";
	
	/**
	 * Stringa del colore Magenta.
	 */
	public static final String MAGENTA = "\u001B[35m";
	
	/**
	 * Stringa del colore Magenta chiaro.
	 */
	public static final String MAGENTA_CHIARO = "\u001B[95m";
	
	/**
	 * Stringa del colore Ciano.
	 */
	public static final String CIANO = "\u001B[36m";
	
	/**
	 * Stringa del colore Ciano chiaro.
	 */
	public static final String CIANO_CHIARO = "\u001B[96m";
	
	/**
	 * Stringa del colore Nero chiaro.
	 */
	public static final String NERO_CHIARO = "\u001B[90m";
	
	/**
	 * Stringa del colore Bianco chiaro.
	 */
	public static final String BIANCO_CHIARO = "\u001B[97m";
	
	/**
	 * Stringa del colore Bianco.
	 */
	public static final String BIANCO = "\u001B[1;37m";
	
	/**
	 * Stringa di annullamento colore.
	 */
	public static final String RESET = "\u001B[0m";
}
