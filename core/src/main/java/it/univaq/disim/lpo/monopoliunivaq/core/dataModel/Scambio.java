package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

public class Scambio  {
	
	private ModScambi mod;
	private Giocatore mittente;
	private Giocatore destinatario;
	private int sProposta;
	private int sRichiesta;
	private CasellaProprieta pProposta;
	private CasellaProprieta pRichiesta;
	private Gioco gioco;
	
	public Scambio(ModScambi mod, Giocatore mittente, Giocatore destinatario, int sProposta, int sRichiesta,
			CasellaProprieta pProposta, CasellaProprieta pRichiesta, Gioco gioco) {
		this.mod = mod;
		this.mittente = mittente;
		this.destinatario = destinatario;
		this.sProposta = sProposta;
		this.sRichiesta = sRichiesta;
		this.pProposta = pProposta;
		this.pRichiesta = pRichiesta;
		this.gioco = gioco;
	}

	public ModScambi getMod() {
		return mod;
	}

	public void setMod(ModScambi mod) {
		this.mod = mod;
	}

	public Giocatore getMittente() {
		return mittente;
	}

	public void setMittente(Giocatore mittente) {
		this.mittente = mittente;
	}

	public Giocatore getDestinatario() {
		return destinatario;
	}

	public void setDestinatario(Giocatore destinatario) {
		this.destinatario = destinatario;
	}

	public int getsProposta() {
		return sProposta;
	}

	public void setsProposta(int sProposta) {
		this.sProposta = sProposta;
	}

	public int getsRichiesta() {
		return sRichiesta;
	}

	public void setsRichiesta(int sRichiesta) {
		this.sRichiesta = sRichiesta;
	}

	public CasellaProprieta getpProposta() {
		return pProposta;
	}

	public void setpProposta(CasellaProprieta pProposta) {
		this.pProposta = pProposta;
	}

	public CasellaProprieta getpRichiesta() {
		return pRichiesta;
	}

	public void setpRichiesta(CasellaProprieta pRichiesta) {
		this.pRichiesta = pRichiesta;
	}

	public Gioco getGioco() {
		return gioco;
	}

	public void setGioco(Gioco gioco) {
		this.gioco = gioco;
	}
}
