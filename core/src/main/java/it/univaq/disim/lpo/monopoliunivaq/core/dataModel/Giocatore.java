package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial") // Per serialVersionUID
public abstract class Giocatore implements Serializable {

	private String nome;
	private int posizione;
	private int portafoglio;
	private boolean inPrigione;
	private boolean isVirtuale;
	private int turniInPrigione;
	private List<Proprietà> myProprietà;
	private List<Stazioni> myStazioni;
	private List<Servizi> myServizi;

	public Giocatore(String n, boolean v) {
		nome = n;
		posizione = 0;
		portafoglio = 500;
		inPrigione = false;
		isVirtuale = v;
		turniInPrigione = 0;
		myProprietà = new ArrayList<>();
		myStazioni = new ArrayList<>();
		myServizi = new ArrayList<>();
	}

	public String getNome() {
		return nome;
	}

	public int getPosizione() {
		return posizione;
	}

	public void setPosizione(int p) {
		posizione = p;
	}

	public int getPortafoglio() {
		return portafoglio;
	}

	public void setPortafoglio(int p) {
		portafoglio = p;
	}

	public boolean getInPrigione() {
		return inPrigione;
	}

	public boolean setInPrigione(boolean p) {
		return inPrigione = p;
	}

	public int getTurniInPrigione() {
		return turniInPrigione;
	}

	public void setTurniInPrigione(int t) {
		turniInPrigione = t;
	}

	public List<Proprietà> getMyProprietà() {
		return myProprietà;
	}

	public List<Stazioni> getMyStazioni() {
		return myStazioni;
	}

	public List<Servizi> getMyServizi() {
		return myServizi;
	}

	public boolean getIsVirtuale() {
		return isVirtuale;
	}

	@Override
	public String toString() {
		return String.format("Nome: %s - Soldi: %d - Posizione: %d", this.nome, this.portafoglio, this.posizione);
	}
}
