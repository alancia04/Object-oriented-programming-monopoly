package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Imprevisti extends Carte {

	public Imprevisti(String s) {
		super(s);
	}

	@Override
	public String toString() {
		return getNome().toString();
	}	

}

