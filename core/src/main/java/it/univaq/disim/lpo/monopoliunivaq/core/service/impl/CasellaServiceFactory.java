package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Casella;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Imprevisti;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Prigioni;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Probabilita;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Proprieta;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Servizi;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Stazioni;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Tasse;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Via;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CasellaService;
import it.univaq.disim.lpo.monopoliunivaq.core.service.CaselleProprietaService;

public class CasellaServiceFactory {
	
	public static <T extends Casella> CasellaService<? extends Casella> getCasellaService(Class<T> c) {
		if(c == Via.class)
			return new ViaImpl();
		if(c == Imprevisti.class)
			return new ImprevistiImpl();
		if(c == Probabilita.class)
			return new ProbabilitaImpl();
		if(c == Tasse.class)
			return new TasseImpl();
		if(c == Prigioni.class)
			return new PrigioniImpl();
		return (CasellaService<?>)CasellaServiceFactory.getCasellaProprietaService(c);
	}
	
	public static <T extends Casella> CaselleProprietaService getCasellaProprietaService(Class<T> c) {
		if(c == Proprieta.class)
			return new ProprietaImpl();
		if(c == Stazioni.class)
			return new StazioniImpl();
		if(c == Servizi.class)
			return new ServiziImpl();
		return null;
	}

}
