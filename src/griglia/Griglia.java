// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 6: la Griglia<T>. Scadenza: domenica 29 novembre 2026. Il pezzo mancante: i campi e i corpi dei metodi.
package griglia;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

/**
 * Una griglia di righe × colonne caselle, per qualunque tipo di valore T. Ogni casella è vuota o
 * contiene un valore (mai null). Le righe e le colonne si contano da 0, dall'alto e da sinistra.
 *
 * IL PEZZO MANCANTE: i campi e i corpi dei metodi segnati «scrivete qui». I contratti sono nei commenti.
 * Non cambiate le intestazioni dei metodi (nome, parametri, tipo restituito) né quella della classe.
 */
public class Griglia<T> implements Iterable<T> {
    private final int righe;
    private final int colonne;
    private final List<T> caselle;

    /**
     * Una griglia con tutte le caselle vuote. Se righe < 1 o colonne < 1 lancia IllegalArgumentException.
     */
    public Griglia(int righe, int colonne) {
        if (righe < 1 || colonne < 1) {
            throw new IllegalArgumentException("Le dimensioni devono essere di almeno 1");
        }
        this.righe = righe;
        this.colonne = colonne;
        caselle = new ArrayList<>(righe * colonne);
        for (int i = 0; i < righe * colonne; i++) {
            caselle.add(null);
        }
    }

    /** Quante righe ha la griglia. */
    public int getRighe() {
        return righe;
    }

    /** Quante colonne ha la griglia. */
    public int getColonne() {
        return colonne;
    }

    /** Vero se la casella (riga, colonna) è dentro la griglia. */
    public boolean isDentro(int riga, int colonna) {
        return riga >= 0 && riga < righe && colonna >= 0 && colonna < colonne;
    }

    /** Il valore nella casella, null se è vuota. Se la casella è fuori lancia IllegalArgumentException. */
    public T get(int riga, int colonna) {
        if (!isDentro(riga, colonna)) {
            throw new IllegalArgumentException("Casella fuori dalla griglia");
        }
        return caselle.get(riga * colonne + colonna);
    }

    /**
     * Mette valore nella casella, al posto di quello che c'era. Se la casella è fuori, o valore è null,
     * lancia IllegalArgumentException e non cambia niente.
     */
    public void metti(int riga, int colonna, T valore) {
        if (!isDentro(riga, colonna) || valore == null) {
            throw new IllegalArgumentException("Casella fuori dalla griglia o valore null");
        }
        caselle.set(riga * colonne + colonna, valore);
    }

    /** Svuota la casella (se era già vuota non cambia niente). Se è fuori lancia IllegalArgumentException. */
    public void svuota(int riga, int colonna) {
        if (!isDentro(riga, colonna)) {
            throw new IllegalArgumentException("Casella fuori dalla griglia");
        }
        caselle.set(riga * colonne + colonna, null);
    }

    /** Vero se la casella è vuota. Se è fuori lancia IllegalArgumentException. */
    public boolean isVuota(int riga, int colonna) {
        return get(riga, colonna) == null;
    }

    /** Vero se nessuna casella è vuota. */
    public boolean isPiena() {
        for (T valore : caselle) {
            if (valore == null) return false;
        }
        return true;
    }

    /**
     * I valori della riga, da sinistra a destra, con null per le caselle vuote. È una lista nuova: se poi
     * cambia la griglia, la lista non cambia; e se la lista si lascia cambiare, cambiarla non cambia la
     * griglia. Se la riga è fuori lancia IllegalArgumentException.
     */
    public List<T> riga(int riga) {
        if (riga < 0 || riga >= righe) {
            throw new IllegalArgumentException("Riga fuori dalla griglia");
        }
        List<T> risultato = new ArrayList<>();
        for (int c = 0; c < colonne; c++) {
            risultato.add(caselle.get(riga * colonne + c));
        }
        return risultato;
    }

    /**
     * I valori della colonna, dall'alto in basso, con null per le caselle vuote. È una lista nuova, come
     * per riga. Se la colonna è fuori lancia IllegalArgumentException.
     */
    public List<T> colonna(int colonna) {
        if (colonna < 0 || colonna >= colonne) {
            throw new IllegalArgumentException("Colonna fuori dalla griglia");
        }
        List<T> risultato = new ArrayList<>();
        for (int r = 0; r < righe; r++) {
            risultato.add(caselle.get(r * colonne + colonna));
        }
        return risultato;
    }

    /**
     * Tutte le linee della griglia, ognuna una lista nuova come per riga (con null per le caselle vuote):
     * prima le righe (dalla 0), poi le colonne (dalla 0); se la griglia è quadrata, poi la diagonale da (0, 0) a
     * (righe - 1, colonne - 1) e quella da (0, colonne - 1) a (righe - 1, 0).
     */
    public List<List<T>> linee() {
        List<List<T>> tutte = new ArrayList<>();
        for (int r = 0; r < righe; r++) {
            tutte.add(riga(r));
        }
        for (int c = 0; c < colonne; c++) {
            tutte.add(colonna(c));
        }
        if (righe == colonne) {
            List<T> diagonale = new ArrayList<>();
            for (int i = 0; i < righe; i++) {
                diagonale.add(caselle.get(i * colonne + i));
            }
            tutte.add(diagonale);

            diagonale = new ArrayList<>();
            for (int i = 0; i < righe; i++) {
                diagonale.add(caselle.get(i * colonne + (colonne - 1 - i)));
            }
            tutte.add(diagonale);
        }
        return tutte;
    }

    /**
     * Il tris: guarda le linee nell'ordine di linee() e restituisce il valore della prima linea piena di valori
     * uguali (equals): ogni casella della linea è piena, e il suo valore è uguale a quello della prima casella.
     * Se nessuna linea è così, restituisce null.
     * Promette: non cambia la griglia.
     * Esempio: in una Griglia<Segno>, tris() è il segno che ha fatto tris, o null se nessuno l'ha fatto.
     */
    public T tris() {
        for (List<T> linea : linee()) {
            T primo = linea.get(0);
            if (primo == null) continue;

            boolean tuttiUguali = true;
            for (T valore : linea) {
                if (valore == null || !primo.equals(valore)) {
                    tuttiUguali = false;
                    break;
                }
            }
            if (tuttiUguali) return primo;
        }
        return null;
    }


    /** La griglia riga per riga, con un punto per le caselle vuote e i valori scritti con il loro toString. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        for (int r = 0; r < getRighe(); r++) {
            for (int c = 0; c < getColonne(); c++) {
                T x = get(r, c);
                s.append(c == 0 ? "" : " ").append(x == null ? "." : x.toString());
            }
            s.append("\n");
        }
        return s.toString();
    }

    /** I valori delle caselle piene, riga per riga, da sinistra a destra (per il for). Ogni chiamata dà un iteratore
     *  nuovo, che parte dalla prima casella piena. */
    @Override
    public Iterator<T> iterator() {
        List<T> nuovaLista = new ArrayList<>();
        for (T valore : caselle) {
            if (valore != null) 
                nuovaLista.add(valore);
        }
        return nuovaLista.iterator();
        
    }
}
