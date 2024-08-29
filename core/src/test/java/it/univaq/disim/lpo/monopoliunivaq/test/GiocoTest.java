package it.univaq.disim.lpo.monopoliunivaq.test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Gioco;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Proprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.dataModel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.ListaNomiGiocatoriVirtuali;
import it.univaq.disim.lpo.monopoliunivaq.test.ListaProprietà;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TabelloneImpl;
import it.univaq.disim.lpo.monopoliunivaq.core.service.impl.TastieraSingleton;

public class GiocoTest {

	// E' un po' cheattare, non so ancora bene come gestire dataModel e Impl
		private Gioco gioco;
		private TastieraSingleton tastiera;

		public GiocoTest(Gioco g) {
			gioco = g;
			tastiera=TastieraSingleton.getIstanza();
		}

	public void iniziaPartita(TabelloneImpl tabImpl, String nomeProprieta) {
//        System.out.println("");

        if (nomeProprieta != null) {
            try {
                ListaProprietà proprieta = ListaProprietà.valueOf(nomeProprieta.toUpperCase());
                String coloreAnsi = proprieta.getAnsiColor();
                System.out.println("Il colore della proprietà " + nomeProprieta + " è: " + coloreAnsi + proprieta.name());
            } catch (IllegalArgumentException e) {
                System.out.println("Proprietà non trovata.");
            }
        }
	}
}
	
