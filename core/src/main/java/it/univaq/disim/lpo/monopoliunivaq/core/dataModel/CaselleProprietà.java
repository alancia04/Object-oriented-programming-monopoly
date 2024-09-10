package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public abstract class CaselleProprietà extends Casella {
	
	private int prezzoAcquisto;
	private int prezzoPagamento;
	private boolean acquistabile;

	public CaselleProprietà(String s, int pA, int pP) {
		super(s);
		prezzoAcquisto = pA;
		prezzoPagamento = pP;
		acquistabile = true;
	}
	
	public int getPrezzoAcquisto() {
		return prezzoAcquisto;
	}
	
	public int getPrezzoPagamento() {
		return prezzoPagamento;
	}
	
	public void setPrezzoPagamento(int p) {
		prezzoPagamento=p;
	}
	
	public boolean getAcquistabile() {
		return acquistabile;
	}
	
	public void setAcquistabile(boolean b) {
		acquistabile=b;
	}

	// Verrà overridato dalle sotto-classi
	public abstract String getNomeColorato();

}
