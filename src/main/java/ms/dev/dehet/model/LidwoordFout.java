package ms.dev.dehet.model;

/**
 * Eén fout lidwoord dat de eigen controle gevonden heeft, bv. "de huis".
 * Lidwoorden en woorden staan in kleine letters en zonder leestekens.
 * positie = het hoeveelste woord in de tekst het lidwoord is (vanaf 1).
 */
public record LidwoordFout(String gevondenLidwoord, String woord, String juistLidwoord, int positie) {

    /** Geeft de foute vorm terug, bv. "de huis". */
    public String fouteVorm() {
        return gevondenLidwoord + " " + woord;
    }

    /** Geeft de juiste vorm terug, bv. "het huis". */
    public String verbetering() {
        return juistLidwoord + " " + woord;
    }
}
