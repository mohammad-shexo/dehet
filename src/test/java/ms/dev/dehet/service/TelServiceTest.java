package ms.dev.dehet.service;

import ms.dev.dehet.model.TelResultaat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelServiceTest {

    // Geen Spring nodig: de service is gewone Java, dus gewoon "new".
    private final TelService service = new TelService();

    @Test
    @DisplayName("Lege tekst geeft 0 - 0 en gelijkspel")
    void legeTekst() {
        TelResultaat resultaat = service.tel("");
        assertEquals(0, resultaat.aantalDe());
        assertEquals(0, resultaat.aantalHet());
        assertTrue(resultaat.isGelijkspel());
    }

    @Test
    @DisplayName("Tekst met alleen spaties of null crasht niet")
    void blancoOfNull() {
        assertEquals(new TelResultaat(0, 0), service.tel("   "));
        assertEquals(new TelResultaat(0, 0), service.tel(null));
    }

    @Test
    @DisplayName("\"hetzelfde\" telt niet als het")
    void hetzelfdeTeltNiet() {
        assertEquals(0, service.tel("Dat is hetzelfde.").aantalHet());
    }

    @Test
    @DisplayName("\"deur\" telt niet als de")
    void deurTeltNiet() {
        assertEquals(0, service.tel("deur").aantalDe());
        // In een zin telt alleen het losse woord "de" mee, niet "deur"
        assertEquals(1, service.tel("Doe de deur dicht").aantalDe());
    }

    @Test
    @DisplayName("Hoofdletters tellen mee: \"De\" en \"HET\"")
    void hoofdletters() {
        TelResultaat resultaat = service.tel("De kat zag HET huis.");
        assertEquals(1, resultaat.aantalDe());
        assertEquals(1, resultaat.aantalHet());
    }

    @Test
    @DisplayName("Evenveel de als het geeft gelijkspel")
    void gelijkspel() {
        TelResultaat resultaat = service.tel("de man en het kind, de vrouw en het huis");
        assertEquals(2, resultaat.aantalDe());
        assertEquals(2, resultaat.aantalHet());
        assertEquals("gelijkspel", resultaat.winnaar());
    }

    @Test
    @DisplayName("Alleen de: de wint")
    void alleenDe() {
        TelResultaat resultaat = service.tel("De kat en de hond.");
        assertEquals(2, resultaat.aantalDe());
        assertEquals(0, resultaat.aantalHet());
        assertEquals("de", resultaat.winnaar());
    }

    @Test
    @DisplayName("Alleen het: het wint")
    void alleenHet() {
        TelResultaat resultaat = service.tel("Het huis en het paard.");
        assertEquals(0, resultaat.aantalDe());
        assertEquals(2, resultaat.aantalHet());
        assertEquals("het", resultaat.winnaar());
    }
}
