package ms.dev.dehet.model;

/**
 * Resultaat van één telling: hoeveel keer "de" en "het" voorkomen.
 * Een record is een onveranderlijke dataklasse: Java maakt de constructor,
 * aantalDe(), aantalHet(), equals(), hashCode() en toString() automatisch.
 */
public record TelResultaat(int aantalDe, int aantalHet) {

    public boolean isGelijkspel() {
        return aantalDe == aantalHet;
    }

    /** Geeft "de", "het" of "gelijkspel" terug. */
    public String winnaar() {
        if (aantalDe > aantalHet) {
            return "de";
        }
        if (aantalHet > aantalDe) {
            return "het";
        }
        return "gelijkspel";
    }
}
