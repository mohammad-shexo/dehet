package ms.dev.dehet.service;

import ms.dev.dehet.model.LidwoordFout;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LidwoordControleService {

    private final WoordenlijstService woordenlijst;

    // Constructor-injectie: Spring geeft de (al ingeladen) woordenlijst mee.
    public LidwoordControleService(WoordenlijstService woordenlijst) {
        this.woordenlijst = woordenlijst;
    }

    public List<LidwoordFout> controleer(String tekst) {
        List<LidwoordFout> fouten = new ArrayList<>();
        if (tekst == null || tekst.isBlank()) {
            return fouten;
        }

        // Splitsen op witruimte (spaties, tabs, enters).
        String[] woorden = tekst.trim().split("\\s+");

        // Tot length - 1: na het laatste woord komt geen woord meer om te controleren.
        for (int i = 0; i < woorden.length - 1; i++) {
            String lidwoord = alleenLeestekensVooraanWeg(woorden[i]).toLowerCase();
            // "het." of "het," is geen lidwoord voor het volgende woord: daar eindigt een zin of zinsdeel.
            if (!lidwoord.equals("de") && !lidwoord.equals("het")) {
                continue;
            }

            String woord = schoonmaken(woorden[i + 1]);
            String juistLidwoord = woordenlijst.zoekLidwoord(woord);

            // Onbekend woord of beide lidwoorden mogelijk: niets melden.
            if (juistLidwoord == null || juistLidwoord.equals(WoordenlijstService.DE_HET)) {
                continue;
            }
            if (!juistLidwoord.equals(lidwoord)) {
                fouten.add(new LidwoordFout(lidwoord, woord, juistLidwoord, i + 1));
            }
        }
        return fouten;
    }

    // "(de" wordt "de", maar "het." blijft "het."
    private String alleenLeestekensVooraanWeg(String woord) {
        return woord.replaceAll("^[^\\p{L}]+", "");
    }

    // Leestekens vooraan en achteraan weg en kleine letters: "Huis," wordt "huis".
    // Een streepje in het midden blijft staan, bv. "3FM-app".
    private String schoonmaken(String woord) {
        return woord.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "").toLowerCase();
    }
}
