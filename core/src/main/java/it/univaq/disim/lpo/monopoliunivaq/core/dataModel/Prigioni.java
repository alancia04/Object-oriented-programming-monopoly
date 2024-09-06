package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Prigioni extends CaselleAzioni {
	
	public Prigioni(String s) {
		super(s);
	}
	
	@Override
	public String toString() {
		return getNome().toString();
	}

}
