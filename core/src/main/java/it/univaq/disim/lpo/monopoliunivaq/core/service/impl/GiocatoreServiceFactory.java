package it.univaq.disim.lpo.monopoliunivaq.core.service.impl;

import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Giocatore;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Umano;
import it.univaq.disim.lpo.monopoliunivaq.core.datamodel.Virtuale;
import it.univaq.disim.lpo.monopoliunivaq.core.service.GiocatoreService;

public class GiocatoreServiceFactory {
	
	public static <T extends Giocatore> GiocatoreService getGiocatoreService(Class<T> c) {
		if(c == Virtuale.class)
			return new VirtualeImpl();
		if(c == Umano.class)
			return new UmanoImpl();
		return null;
	}

}
