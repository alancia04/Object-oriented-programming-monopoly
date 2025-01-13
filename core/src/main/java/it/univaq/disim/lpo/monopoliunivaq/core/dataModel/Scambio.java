package it.univaq.disim.lpo.monopoliunivaq.core.datamodel;

/**
 * Rappresenta una proposta di scambio tra due giocatori.
 * <p>
 * Questa classe contiene i dettagli di uno scambio, inclusi i giocatori coinvolti, 
 * le somme di denaro proposte e richieste, e le proprietà oggetto dello scambio.
 * </p>
 * 
 */
public class Scambio {

    private ModScambi mod; // Modalità dello scambio
    private Giocatore mittente; // Giocatore che propone lo scambio
    private Giocatore destinatario; // Giocatore che riceve la proposta
    private int sProposta; // Somma di denaro proposta dal mittente
    private int sRichiesta; // Somma di denaro richiesta dal destinatario
    private CasellaProprieta pProposta; // Proprietà proposta dal mittente
    private CasellaProprieta pRichiesta; // Proprietà richiesta dal destinatario
    private Gioco gioco; //L'istanza del gioco corrente.

    /**
     * Crea una nuova proposta di scambio.
     * 
     * @param mod La modalità dello scambio.
     * @param mittente Il giocatore che propone lo scambio.
     * @param destinatario Il giocatore che riceve la proposta.
     * @param sProposta La somma di denaro proposta dal mittente.
     * @param sRichiesta La somma di denaro richiesta dal destinatario.
     * @param pProposta La proprietà proposta dal mittente.
     * @param pRichiesta La proprietà richiesta dal destinatario.
     * @param gioco Lo stato del gioco durante lo scambio.
     */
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

    /**
     * Restituisce la modalità dello scambio.
     * 
     * @return La modalità dello scambio.
     */
    public ModScambi getMod() {
        return mod;
    }

    /**
     * Imposta la modalità dello scambio.
     * 
     * @param mod La modalità dello scambio.
     */
    public void setMod(ModScambi mod) {
        this.mod = mod;
    }

    /**
     * Restituisce il giocatore che propone lo scambio.
     * 
     * @return Il giocatore che propone lo scambio.
     */
    public Giocatore getMittente() {
        return mittente;
    }

    /**
     * Imposta il giocatore che propone lo scambio.
     * 
     * @param mittente Il giocatore che propone lo scambio.
     */
    public void setMittente(Giocatore mittente) {
        this.mittente = mittente;
    }

    /**
     * Restituisce il giocatore destinatario della proposta.
     * 
     * @return Il giocatore destinatario.
     */
    public Giocatore getDestinatario() {
        return destinatario;
    }

    /**
     * Imposta il giocatore destinatario della proposta.
     * 
     * @param destinatario Il giocatore destinatario.
     */
    public void setDestinatario(Giocatore destinatario) {
        this.destinatario = destinatario;
    }

    /**
     * Restituisce la somma di denaro proposta dal mittente.
     * 
     * @return La somma proposta.
     */
    public int getsProposta() {
        return sProposta;
    }

    /**
     * Imposta la somma di denaro proposta dal mittente.
     * 
     * @param sProposta La somma proposta.
     */
    public void setsProposta(int sProposta) {
        this.sProposta = sProposta;
    }

    /**
     * Restituisce la somma di denaro richiesta dal destinatario.
     * 
     * @return La somma richiesta.
     */
    public int getsRichiesta() {
        return sRichiesta;
    }

    /**
     * Imposta la somma di denaro richiesta dal destinatario.
     * 
     * @param sRichiesta La somma richiesta.
     */
    public void setsRichiesta(int sRichiesta) {
        this.sRichiesta = sRichiesta;
    }

    /**
     * Restituisce la proprietà proposta dal mittente.
     * 
     * @return La proprietà proposta.
     */
    public CasellaProprieta getpProposta() {
        return pProposta;
    }

    /**
     * Imposta la proprietà proposta dal mittente.
     * 
     * @param pProposta La proprietà proposta.
     */
    public void setpProposta(CasellaProprieta pProposta) {
        this.pProposta = pProposta;
    }

    /**
     * Restituisce la proprietà richiesta dal destinatario.
     * 
     * @return La proprietà richiesta.
     */
    public CasellaProprieta getpRichiesta() {
        return pRichiesta;
    }

    /**
     * Imposta la proprietà richiesta dal destinatario.
     * 
     * @param pRichiesta La proprietà richiesta.
     */
    public void setpRichiesta(CasellaProprieta pRichiesta) {
        this.pRichiesta = pRichiesta;
    }
    
    /**
     * Restituisce l'istanza corrente del gioco.
     * 
     * @return Lo stato attuale del gioco.
     */
	public Gioco getGioco() {
		return gioco;
	}
	
	/**
	 * Imposta l'istanza del gioco.
	 * 
	 * @param gioco Da impostare come stato attuale del gioco.
	 */
	public void setGioco(Gioco gioco) {
		this.gioco = gioco;
	}
}
