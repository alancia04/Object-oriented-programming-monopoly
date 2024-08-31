package it.univaq.disim.lpo.monopoliunivaq.test;

import it.univaq.disim.lpo.monopoliunivaq.core.*;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.*;
import it.univaq.disim.lpo.monopoliunivaq.core.service.*;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.*;


//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;

class RunnerTest {
	
	public static void main(String[] args) {
        // Creare un'istanza del gioco e del tabellone
        GiocoTest gioco = new GiocoTest(new Gioco());
        TabelloneImpl tabelloneImpl = new TabelloneImpl();

        // Testate una proprietà per ogni colore
        String[] nomiProprietaTest = {"P1","P4", "P7", "P10", "P15", "P18", "P20","P22", "P25", "P30", "P32", "P36"};

        for (String nomeProprieta : nomiProprietaTest) {
            System.out.println("Testando la proprietà: " + nomeProprieta);
            gioco.iniziaPartita(tabelloneImpl, nomeProprieta);
            System.out.println("----------------------------------------------------");
        }
    }
}

