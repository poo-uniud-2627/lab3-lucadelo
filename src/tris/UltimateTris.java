// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati
    private final int DIM = 3;

    private boolean turnoAttualeX;
    private Griglia<Griglia<Segno>> trisGrande;
    private int rigaDestinazione; 
    private int colonnaDestinazione; 

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        turnoAttualeX = true; 
        trisGrande = new Griglia<Griglia<Segno>>(DIM, DIM);
        rigaDestinazione = -1;      // ovunque si voglia
        colonnaDestinazione = -1;   // ovunque si voglia

        for(int i = 0; i < DIM; i++){
            for(int j = 0; j < DIM; j++){
                trisGrande.metti(i, j, new Griglia<Segno>(DIM, DIM));
            }
        }
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        if (turnoAttualeX){
            return Segno.X;
        }
        return Segno.O;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if(!isDentroGriglia(rigaGrande, colonnaGrande) || !isDentroGriglia(riga, colonna)){
            throw new IllegalArgumentException("Le dimensioni sono sbagliate!");
        }
        return trisGrande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        if(!isDentroGriglia(rigaGrande, colonnaGrande)){
            throw new IllegalArgumentException("Le dimensioni sono sbagliate!");
        }
        return trisGrande.get(rigaGrande, colonnaGrande).tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        Griglia<Segno> trisRisultato = new Griglia<>(DIM, DIM);
        for(int i = 0; i < DIM; i++){
            for(int j = 0; j < DIM; j++){
                if(getVincitore(i, j) != null){
                    trisRisultato.metti(i, j, getVincitore(i, j));
                }
            }
        }
        return trisRisultato.tris();
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if(getVincitore() != null){
            return true;
        }
        for(int i = 0; i < DIM; i++){
            for(int j = 0; j < DIM; j++){
                if(!isTrisPiccoloFinito(i, j))
                    return false;
            }
        }
        return true;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if(!isDentroGriglia(rigaGrande, colonnaGrande) || !isDentroGriglia(riga, colonna)){
            return false;
        }
        if(isFinita() || get(rigaGrande, colonnaGrande, riga, colonna) != null){
            return false;
        }
        if(isTrisPiccoloFinito(rigaGrande, colonnaGrande)){
            return false;
        }
        if((rigaDestinazione != -1 && colonnaDestinazione != -1) && (rigaGrande != rigaDestinazione || colonnaGrande != colonnaDestinazione) && !isTrisPiccoloFinito(rigaDestinazione, colonnaDestinazione)){
            return false;
        }
        return true;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if(!isValida(rigaGrande, colonnaGrande, riga, colonna)){
            throw new IllegalArgumentException("Mossa non valida");
        }
        
        trisGrande.get(rigaGrande, colonnaGrande).metti(riga, colonna, getTurno());

        this.rigaDestinazione = riga;
        this.colonnaDestinazione = colonna;
        turnoAttualeX = !turnoAttualeX;
    }

    /**
     * Restituisce true se il tris piccolo è finito: qualcuno ha vinto oppure è pieno
     */
    private boolean isTrisPiccoloFinito(int rigaGrande, int colonnaGrande){
        return trisGrande.get(rigaGrande, colonnaGrande).tris() != null || trisGrande.get(rigaGrande, colonnaGrande).isPiena();
    }

    /**
     * Restituisce true se la casella indicata dalle due coordinate è dentro la griglia (grande o piccola);
     */
    private boolean isDentroGriglia(int riga, int colonna){
        return riga >= 0 && riga < DIM && colonna >= 0 && colonna < DIM;
    }

}
