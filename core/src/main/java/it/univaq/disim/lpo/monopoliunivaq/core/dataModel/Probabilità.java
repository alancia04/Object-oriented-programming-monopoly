package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Probabilità extends Carte {

	public Probabilità(String s) {
		super(s);
	}

	@Override
	public String toString() {
		return getNome().toString();
	}	

}
