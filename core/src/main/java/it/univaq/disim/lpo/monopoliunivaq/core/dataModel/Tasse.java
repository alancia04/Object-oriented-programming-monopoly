package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Tasse extends CaselleAzioni {
	
	public Tasse(String s) {
		super(s);
	}
	
	@Override
	public String toString() {
		return getNome().toString();
	}


}
