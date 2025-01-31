package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

/**
 * Factory per la creazione di implementazioni dei servizi associati ai giocatori.
 * 
 */
public class GiocatoreServiceFactory {
	
	/**
	 * Restituisce l'implementazione del servizio specifico associato ad un giocatore a seconda
	 * che sia Umano o Virtuale. 
	 * 
	 * @param <T> Tipo di giocatore che estende {@link Giocatore}.
	 * @param c	  Classe del giocatore.
	 * @return L'implementazione di un giocatore: UmanoImpl o VirtualeImpl
	 */
	public static <T extends Giocatore> GiocatoreService getGiocatoreService(Class<T> c) {
		if(c == Virtuale.class)
			return new VirtualeImpl();
		if(c == Umano.class)
			return new UmanoImpl();
		return null;
	}

}
