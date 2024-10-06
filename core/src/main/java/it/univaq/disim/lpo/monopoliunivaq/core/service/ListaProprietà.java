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
    P1(new Color(0), 1), 
    P2(new Color(0), 2), 
    P3(new Color(0), 3), 
    P4(Color.CYAN, 4),
    P5(Color.CYAN, 5),
    P6(Color.CYAN, 6),
    P7(Color.GREEN, 7),
    P8(Color.GREEN, 8),
    P9(Color.GREEN, 9),
    P10(new Color(1), 10), 
    P11(new Color(1), 11), 
    P12(new Color(1), 12), 
    P13(Color.RED, 13),
    P14(Color.RED, 14),
    P15(Color.RED, 15),
    P16(new Color(2), 16), 
    P17(new Color(2), 17), 
    P18(new Color(2), 18), 
    P19(Color.MAGENTA, 19),
    P20(Color.MAGENTA, 20),
    P21(Color.MAGENTA, 21),
    P22(Color.BLUE, 22),
    P23(Color.BLUE, 23),
    P24(Color.BLUE, 24),
    P25(new Color(3), 25), 
    P26(new Color(3), 26), 
    P27(new Color(3), 27), 
    P28(new Color(4), 28), 
    P29(new Color(4), 29), 
    P30(new Color(4), 30), 
    P31(Color.GRAY, 31), 
    P32(Color.GRAY, 32), 
    P33(Color.GRAY, 33), 
    P34(new Color(5), 34),    
    P35(new Color(5), 35), 
    P36(new Color(5), 36); 
    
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
