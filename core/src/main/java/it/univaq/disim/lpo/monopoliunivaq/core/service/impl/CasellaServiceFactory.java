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

/**
 * Factory per la creazione delle implementazioni delle caselle in base al loro tipo. 
 * 
 */
public class CasellaServiceFactory {
	
	/**
	 * Restituisce l'implementazione del servizio specifico associato a una {@link CasellaAzione}.
     * <p>
     * Questo metodo determina il tipo di casella fornito come parametro e restituisce 
     * l'implementazione concreta del servizio corrispondente.
     * </p>
     * 
	 * @param <T> Il tipo generico che estende {@link Casella}.
	 * @param c	  La classe di una casella azione.
	 * @return Ritorna l'implementazione di una casella (Via, Imprevisto, Probabilità, Tassa o Prigione).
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
	 * Restituisce l'implementazione del servizio specifico associato a una {@link CasellaProprieta}.
	 * <p>
     * Questo metodo determina il tipo di casella proprietà (Proprietà, Stazione, o Servizio) 
     * e ne restituisce l'implementazione corrispondente.
     * </p>
     * 
	 * @param <T> Il tipo generico della casella, che estende {@link Casella}.
	 * @param c   La classe di una casella proprietà.
	 * @return Ritorna l'implementazione di una casella (Proprietà, Stazione o Servizio).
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
