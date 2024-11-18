package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

import java.awt.Color;
import it.univaq.disim.lpo.monopoliunivaq.core.service.Colorato;

public enum ListaTerzine implements Colorato{
	
	AssassinsCreedII(new Color(0)), 
    
    TheLegendOfZelda(Color.CYAN),
    
    BlackOps2(Color.GREEN),	
    
    Fortnite(new Color(1)),
    
    GTAV(Color.RED),
    
    TheLastOfUs(new Color(2)),
    
    AssassinsCreedOdyssey(Color.MAGENTA), 
    
    GodOfWar(Color.BLUE),
    
    HollowKnight(new Color(3)), 
    
    SonicTheHedgehog(new Color(4)), 
    
    RedDeadRedemption(Color.GRAY),
    
    DarkSouls(new Color(5));
    
    private final Color color;
    
    ListaTerzine(Color c) {
        color = c;
    }

	@Override
	public Color getColor() {
		return color;
	}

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
	
	public static String getNomeTerzina(Color color) {
		for(ListaTerzine lt : ListaTerzine.values()) {
			if(lt.getColor().equals(color))
				return lt.getAnsiColor() + lt.toString() + Colorato.RESET;
		}
		return null;
	}

}
