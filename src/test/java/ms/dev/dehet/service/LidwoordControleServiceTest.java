package ms.dev.dehet.service;

import ms.dev.dehet.model.LidwoordFout;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LidwoordControleServiceTest {

    // Geen Spring nodig: we geven de woordenlijst zelf mee via de constructor.
    private static final LidwoordControleService service =
            new LidwoordControleService(new WoordenlijstService());

    @Test
    @DisplayName("\"de huis\" is fout, juist is \"het huis\"")
    void deHuisIsFout() {
        List<LidwoordFout> fouten = service.controleer("de huis");
        assertEquals(1, fouten.size());
        LidwoordFout fout = fouten.get(0);
        assertEquals("de", fout.gevondenLidwoord());
        assertEquals("huis", fout.woord());
        assertEquals("het", fout.juistLidwoord());
        assertEquals("het huis", fout.verbetering());
        assertEquals(1, fout.positie());
    }

    @Test
    @DisplayName("\"het huis\" is juist")
    void hetHuisIsJuist() {
        assertTrue(service.controleer("het huis").isEmpty());
    }

    @Test
    @DisplayName("\"de huizen\" (meervoud) geeft geen fout")
    void meervoud() {
        assertTrue(service.controleer("de huizen").isEmpty());
    }

    @Test
    @DisplayName("Onbekend woord geeft geen fout")
    void onbekendWoord() {
        assertTrue(service.controleer("het blablawoord").isEmpty());
    }

    @Test
    @DisplayName("\"ik zie het.\" geeft geen fout")
    void hetAlsVoornaamwoord() {
        assertTrue(service.controleer("ik zie het.").isEmpty());
        // Ook niet als er na de punt een nieuwe zin begint
        assertTrue(service.controleer("Ik zie het. Kat en hond spelen.").isEmpty());
    }

    @Test
    @DisplayName("\"De huis\" met hoofdletter is fout")
    void hoofdletter() {
        List<LidwoordFout> fouten = service.controleer("De huis is groot.");
        assertEquals(1, fouten.size());
        assertEquals("het huis", fouten.get(0).verbetering());
    }

    @Test
    @DisplayName("Leestekens na het woord: \"de huis,\" en \"de huis.\" zijn fout")
    void leestekens() {
        assertEquals(1, service.controleer("Ik zag de huis, de kat.").size());
        assertEquals(1, service.controleer("Ik zag de huis.").size());
    }

    @Test
    @DisplayName("Woord met de én het (\"boek\") wordt overgeslagen")
    void beideLidwoorden() {
        assertTrue(service.controleer("het boek en de boek").isEmpty());
    }

    @Test
    @DisplayName("Meerdere fouten met hun positie")
    void meerdereFouten() {
        List<LidwoordFout> fouten = service.controleer("Het kat zit in de huis");
        assertEquals(2, fouten.size());
        assertEquals("de kat", fouten.get(0).verbetering());
        assertEquals(1, fouten.get(0).positie());
        assertEquals("het huis", fouten.get(1).verbetering());
        assertEquals(5, fouten.get(1).positie());
    }

    @Test
    @DisplayName("Lege tekst geeft een lege lijst")
    void legeTekst() {
        assertTrue(service.controleer("").isEmpty());
        assertTrue(service.controleer(null).isEmpty());
    }
}
