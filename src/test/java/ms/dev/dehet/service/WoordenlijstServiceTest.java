package ms.dev.dehet.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WoordenlijstServiceTest {

    // static: de lijst wordt maar één keer ingelezen voor alle tests samen.
    private static final WoordenlijstService woordenlijst = new WoordenlijstService();

    @Test
    @DisplayName("De lijst wordt ingelezen")
    void lijstIsIngeladen() {
        assertTrue(woordenlijst.aantalWoorden() > 20000);
    }

    @Test
    @DisplayName("Gekende woorden geven het juiste lidwoord")
    void gekendeWoorden() {
        assertEquals("het", woordenlijst.zoekLidwoord("huis"));
        assertEquals("de", woordenlijst.zoekLidwoord("kat"));
    }

    @Test
    @DisplayName("Opzoeken werkt ook met een hoofdletter")
    void hoofdletter() {
        assertEquals("het", woordenlijst.zoekLidwoord("Huis"));
    }

    @Test
    @DisplayName("Woord met twee lidwoorden geeft de/het")
    void beideLidwoorden() {
        assertEquals(WoordenlijstService.DE_HET, woordenlijst.zoekLidwoord("boek"));
    }

    @Test
    @DisplayName("Onbekend woord, meervoud en hoofding geven null")
    void onbekend() {
        assertNull(woordenlijst.zoekLidwoord("blablawoord"));
        assertNull(woordenlijst.zoekLidwoord("huizen"));
        assertNull(woordenlijst.zoekLidwoord("group"));
    }
}
