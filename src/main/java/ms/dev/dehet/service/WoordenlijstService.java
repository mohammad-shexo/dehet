package ms.dev.dehet.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class WoordenlijstService {

    public static final String DE_HET = "de/het";
    private static final String BESTAND = "/data/gender.tsv";

    // Sleutel = woord in kleine letters, waarde = "de", "het" of "de/het".
    private final Map<String, String> lidwoorden = new HashMap<>();

    // Een @Service is standaard een singleton: Spring maakt hem één keer aan bij het opstarten,
    // dus het bestand wordt ook maar één keer ingelezen.
    public WoordenlijstService() {
        try (InputStream in = getClass().getResourceAsStream(BESTAND)) {
            if (in == null) {
                throw new IllegalStateException("Woordenlijst niet gevonden: " + BESTAND);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            reader.readLine(); // eerste regel is de hoofding "article<TAB>group"
            String regel;
            while ((regel = reader.readLine()) != null) {
                voegToe(regel);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Woordenlijst kon niet gelezen worden", e);
        }
    }

    private void voegToe(String regel) {
        String[] kolommen = regel.split("\t");
        if (kolommen.length != 2) {
            return;
        }
        String lidwoord = kolommen[0];
        String woord = kolommen[1].toLowerCase();

        // "-" (eigennamen, afkortingen) en kapotte regels slaan we over.
        if (!lidwoord.equals("de") && !lidwoord.equals("het") && !lidwoord.equals(DE_HET)) {
            return;
        }

        // Hetzelfde woord kan met en zonder hoofdletter voorkomen (bv. "Android" en "android").
        // Spreken die twee elkaar tegen, dan zijn beide lidwoorden mogelijk.
        String bestaand = lidwoorden.get(woord);
        if (bestaand != null && !bestaand.equals(lidwoord)) {
            lidwoord = DE_HET;
        }
        lidwoorden.put(woord, lidwoord);
    }

    /** Geeft "de", "het" of "de/het" terug, of null als het woord niet in de lijst staat. */
    public String zoekLidwoord(String woord) {
        return lidwoorden.get(woord.toLowerCase());
    }

    public int aantalWoorden() {
        return lidwoorden.size();
    }
}
