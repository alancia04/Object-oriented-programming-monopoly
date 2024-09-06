package it.univaq.disim.lpo.monopoliunivaq.core.dataModel;

@SuppressWarnings("serial")	// Per serialVersionUID
public class Via extends CaselleAzioni {
	
	private int posizionePartenza;
	private int posizioneArrivo;
	
	public Via(String s) {
		super(s);
	}
	
	public int getPosizionePartenza() {
		return posizionePartenza;
	}
	
	public void setPosizionePartenza(int p) {
		this.posizionePartenza=p;
	}
	
	public int getPosizioneArrivo() {
		return posizioneArrivo;
	}
	
	public void setPosizioneArrivo(int p) {
		this.posizioneArrivo=p;
	}
		
	@Override
	public String toString() {
		return getNome().toString();
	}

}
