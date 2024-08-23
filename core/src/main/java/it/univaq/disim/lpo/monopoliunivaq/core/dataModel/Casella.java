package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

public abstract class Casella {
	
	private String nome;
	
	public Casella(String s) {
		nome=s;
	}

	public String getNome() {
		return nome;
	}

}
