package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.awt.Color;

import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;

/**
 * Lista delle Proprietà.
 * <p>
 * Ogni costante enum rappresenta una proprietà con un colore associato e un numero identificativo.
 * </p>
 * 
 */
public enum ListaProprieta implements Colorato {
    
	// Associazione dei colori alle Proprietà
    Forlì(new Color(0)), 			//Assassin's Creed II
    Monteriggioni(new Color(0)), 
    Firenze(new Color(0)), 
    
    PianadiHyrule(Color.CYAN),		//Zelda
    LagoHylia(Color.CYAN),
    Termina(Color.CYAN),
    
    Hijacked(Color.GREEN),			//Black Ops 2
    Meltdown(Color.GREEN),
    Promenade(Color.GREEN),	
    
    LandeLetali(new Color(1)),		//Fortnite
    PiccoPolare(new Color(1)),
    Pinnacoli(new Color(1)),
    
    LosSantos(Color.RED),			//GTA5
    CaioPerico(Color.RED),
    NorthYankton(Color.RED),
    
    ForteMacleod(new Color(2)), 	//TheLastOfUs
    Canmore(new Color(2)), 
    Okotoks(new Color(2)), 
    
    Attica(Color.MAGENTA),			//Assassin's Creed Odyssey
    Mykonos(Color.MAGENTA), 
    Cefalonia(Color.MAGENTA), 
    
    Midgard(Color.BLUE),			//GodOfWar
    LagoDeiNove(Color.BLUE),
    Alfheim(Color.BLUE), 
    
    HowlingCliffs(new Color(3)),    //Hollow Knight
    Deepnest(new Color(3)), 
    CityOfTears(new Color(3)), 
    
    RooftopRun(new Color(4)), 			//Sonic
    CrisisCity(new Color(4)), 
    AquariumPark(new Color(4)), 
    
    NewAustin(Color.GRAY), 			//Red Dead Redemption
    RioBravo(Color.GRAY), 
    Ambarino(Color.GRAY), 
    
    CittàInfame(new Color(5)),      //Dark Souls
    AnorLondo(new Color(5)), 
    LostIzalith(new Color(5)); 
    
    private final Color color;  
    
    /**
     * Costruttore per l'enum ListaProprietà.
     * 
     * @param color Colore associato alla proprietà
     * @param numero Numero identificativo della proprietà
     */
    ListaProprieta(Color c) {
        color = c;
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
    
}
