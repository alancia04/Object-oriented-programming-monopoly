package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Imprevisto;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Prigione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Probabilita;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizio;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazione;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Tassa;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaProprietaService;

public class CasellaServiceFactory {
	
	/**
	 * Restituisce il tipo di una casella
	 * 
	 * @param c	Una casella service
	 * @return	Ritorna il tipo di una casella (Via, Imprevisto, Probabilità, Tassa o Prigione)
	 */
	public static <T extends Casella> CasellaService<? extends Casella> getCasellaService(Class<T> c) {
		if(c == Via.class)
			return new ViaImpl();
		if(c == Imprevisto.class)
			return new ImprevistoImpl();
		if(c == Probabilita.class)
			return new ProbabilitaImpl();
		if(c == Tassa.class)
			return new TassaImpl();
		if(c == Prigione.class)
			return new PrigioneImpl();
		return (CasellaService<?>)CasellaServiceFactory.getCasellaProprietaService(c);
	}
	
	/**
	 * Restituisce il tipo di una casella
	 * 
	 * @param c Una casella proprietà
	 * @return Ritorna il tipo di una casella (Proprietà, Stazione o Servizio)
	 */
	public static <T extends Casella> CasellaProprietaService getCasellaProprietaService(Class<T> c) {
		if(c == Proprieta.class)
			return new ProprietaImpl();
		if(c == Stazione.class)
			return new StazioneImpl();
		if(c == Servizio.class)
			return new ServizioImpl();
		return null;
	}

}
