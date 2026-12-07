package ms.dev.dehet.service;

import ms.dev.dehet.model.LanguageToolFout;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageToolServiceTest {

    // static: LanguageTool opstarten duurt ongeveer 2 seconden, dus maar één keer voor alle tests samen.
    private static final LanguageToolService service = new LanguageToolService();

    @Test
    @DisplayName("\"het auto\" wordt gevonden (regel HET_FIETS)")
    void hetAuto() {
        List<LanguageToolFout> fouten = service.controleer("Ik heb het auto gekocht.");

        assertEquals(1, fouten.size());
        assertEquals("het auto", fouten.get(0).fragment());
        assertEquals("de auto", fouten.get(0).suggesties());
    }

    @Test
    @DisplayName("\"De huis\" wordt gevonden en de uitleg bevat geen tags (regel DE_IPV_HET)")
    void deHuis() {
        List<LanguageToolFout> fouten = service.controleer("De huis is groot.");

        assertEquals(1, fouten.size());
        assertEquals("De", fouten.get(0).fragment());
        assertEquals("Het", fouten.get(0).suggesties());
        assertFalse(fouten.get(0).uitleg().contains("<suggestion>"));
    }

    @Test
    @DisplayName("\"de meisje\" wordt gevonden en alle suggesties worden getoond (regel DE_ONVERWACHT)")
    void deMeisje() {
        List<LanguageToolFout> fouten = service.controleer("Ik zie de meisje.");

        assertEquals(1, fouten.size());
        assertEquals("de meisje", fouten.get(0).fragment());
        assertEquals("meisje / het meisje / dat meisje / dit meisje", fouten.get(0).suggesties());
    }

    @Test
    @DisplayName("\"Het auto\" aan het begin van de tekst wordt gevonden")
    void hetAutoMetHoofdletter() {
        List<LanguageToolFout> fouten = service.controleer("Het auto");

        assertEquals(1, fouten.size());
        assertEquals("De auto", fouten.get(0).suggesties());
    }

    @Test
    @DisplayName("\"het auto\" met kleine letter aan het begin wordt ook gevonden")
    void hetAutoKleineLetter() {
        List<LanguageToolFout> fouten = service.controleer("het auto is rood.");

        assertEquals(1, fouten.size());
        assertEquals("het auto", fouten.get(0).fragment());
        assertEquals("de auto", fouten.get(0).suggesties());
    }

    @Test
    @DisplayName("\"de meisje\" met kleine letter aan het begin wordt ook gevonden")
    void deMeisjeKleineLetter() {
        List<LanguageToolFout> fouten = service.controleer("de meisje");

        assertEquals(1, fouten.size());
        assertEquals("de meisje", fouten.get(0).fragment());
    }

    @Test
    @DisplayName("Bekende beperking: \"Ik zie het auto.\" wordt door LanguageTool niet gevonden")
    void hetAutoNaZien() {
        assertTrue(service.controleer("Ik zie het auto.").isEmpty());
    }

    @Test
    @DisplayName("\"Het grote boom\" wordt door LanguageTool niet gevonden")
    void bijvoeglijkNaamwoordErtussen() {
        assertTrue(service.controleer("Het grote boom staat daar.").isEmpty());
    }

    @Test
    @DisplayName("Lege tekst geeft geen fouten")
    void legeTekst() {
        assertTrue(service.controleer("").isEmpty());
        assertTrue(service.controleer("   ").isEmpty());
    }
}
