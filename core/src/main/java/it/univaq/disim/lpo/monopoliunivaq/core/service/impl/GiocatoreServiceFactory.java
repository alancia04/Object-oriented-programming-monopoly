package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

/**
 * Factory per la creazione di servizi associati ai giocatori.
 * 
 */
public class GiocatoreServiceFactory {
	
	/**
	 * Ritorna il tipo di un giocatore.
	 * 
	 * @param <T> Tipo di giocatore che estende {@link Giocatore}.
	 * @param c	  Il giocatore del quale si vuole sapere il tipo.
	 * @return Il tipo di un giocatore: umano o virtuale.
	 */
	public static <T extends Giocatore> GiocatoreService getGiocatoreService(Class<T> c) {
		if(c == Virtuale.class)
			return new VirtualeImpl();
		if(c == Umano.class)
			return new UmanoImpl();
		return null;
	}

}
