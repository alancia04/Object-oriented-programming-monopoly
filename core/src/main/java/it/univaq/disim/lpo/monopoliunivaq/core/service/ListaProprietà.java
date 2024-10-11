package it.univaq.disim.lpo.monopoliunivaq.core.service;

import java.awt.Color;

/**
 * Lista delle Proprietà.
 * <p>
 * Ogni costante enum rappresenta una proprietà con un colore associato e un numero identificativo.
 * </p>
 * 
 */
public enum ListaProprietà implements Colorato {
    
	// Associazione dei colori alle Proprietà
    Forlì(new Color(0), 1), 			//Assassin's Creed II
    Monteriggioni(new Color(0), 2), 
    Firenze(new Color(0), 3), 
    
    PianadiHyrule(Color.CYAN, 4),		//Zelda
    LagoHylia(Color.CYAN, 5),
    Termina(Color.CYAN, 6),
    
    Hijacked(Color.GREEN, 7),			//Black Ops 2
    Meltdown(Color.GREEN, 8),
    Promenade(Color.GREEN, 9),	
    
    LandeLetali(new Color(1), 10),		//Fortnite
    PiccoPolare(new Color(1), 11),
    Pinnacoli(new Color(1), 12),
    
    LosSantos(Color.RED, 13),			//GTA5
    CaioPerico(Color.RED, 14),
    NorthYankton(Color.RED, 15),
    
    ForteMacleod(new Color(2), 16), 	//TheLastOfUs
    Canmore(new Color(2), 17), 
    Okotoks(new Color(2), 18), 
    
    Attica(Color.MAGENTA, 19),			//Assassin's Creed Odyssey
    Mykonos(Color.MAGENTA, 19), 
    Cefalonia(Color.MAGENTA, 19), 
    
    Midgard(Color.BLUE, 22),			//GodOfWar
    LagoDeiNove(Color.BLUE, 23),
    Alfheim(Color.BLUE, 24), 
    
    HowlingCliffs(new Color(3), 25),    //Hollow Knight
    Deepnest(new Color(3), 26), 
    CityOfTears(new Color(3), 27), 
    
    Hunted(new Color(4), 28), 			//Black Ops 3
    Combine(new Color(4), 29), 
    Nuketown(new Color(4), 30), 
    
    NewAustin(Color.GRAY, 31), 			//Red Dead Redemption
    RioBravo(Color.GRAY, 32), 
    Ambarino(Color.GRAY, 33), 
    
    CittàInfame(new Color(5), 34),      //Dark Souls
    AnorLondo(new Color(5), 35), 
    LostIzalith(new Color(5), 36); 
    
    private final Color color;  
    private final int numero;    
    
    /**
     * Costruttore per l'enum ListaProprietà.
     * 
     * @param color Colore associato alla proprietà
     * @param numero Numero identificativo della proprietà
     */
    ListaProprietà(Color color, int numero) {
        this.color = color;
        this.numero = numero;
    }
    
    /**
     * Restituisce il colore associato alla proprietà.
     * 
     * @return Colore della proprietà
     */
    @Override
    public Color getColor() {
        return color;
    }
    
    /**
     * Restituisce il codice ANSI per il colore della proprietà.
     * 
     * @return Codice ANSI per il colroe della proprietà, oppure reset se il colore non è riconosciuto
     */
    @Override
    public String getAnsiColor() {
        if (color.equals(Color.RED)) {
            return Colorato.ROSSO; 
        } else if (color.equals(new Color(2))) {
            return Colorato.GIALLO; 
        } else if (color.equals(Color.BLUE)) {
            return Colorato.BLU_CHIARO; 
        } else if (color.equals(Color.CYAN)) {
            return Colorato.CIANO; 
        } else if (color.equals(Color.MAGENTA)) {
            return Colorato.MAGENTA; 
        } else if (color.equals(new Color(5))) {
            return Colorato.GIALLO_CHIARO; 
        } else if (color.equals(new Color(3))) {
            return Colorato.BIANCO_CHIARO; 
        } else if (color.equals(Color.GREEN)) {
            return Colorato.VERDE; 
        } else if (color.equals(Color.GRAY)) {
            return Colorato.ROSSO_CHIARO; 
        } else if (color.equals(new Color(1))) {
            return Colorato.CIANO_CHIARO; 
        } else if (color.equals(new Color(4))) {
            return Colorato.VERDE_CHIARO; 
        } else if (color.equals(new Color(0))) {
            return Colorato.MAGENTA_CHIARO; 
        } else {
            return Colorato.RESET; // Codice ANSI per il reset (nessun colore)
        }
    }
    
    /**
     * Restituisce il numero identificativo associato alla proprietà.
     * 
     * @return Numero della proprietà
     */
    @Override
    public int getNumero() {
        return numero;
    }
}
