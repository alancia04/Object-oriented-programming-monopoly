package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;

@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class Casella implements Serializable{
	
	private String nome;
	
	public Casella(String s) {
		nome=s;
	}

	public String getNome() {
		return nome.toString();
	}

}
