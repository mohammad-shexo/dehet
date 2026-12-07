package ms.dev.dehet.service;

import ms.dev.dehet.model.LanguageToolFout;
import org.languagetool.JLanguageTool;
import org.languagetool.Languages;
import org.languagetool.rules.RuleMatch;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class LanguageToolService {

    // Alleen deze regels van LanguageTool gaan over lidwoorden; de rest (spelling, stijl ...) laat ik weg.
    private static final Set<String> LIDWOORD_REGELS = Set.of("HET_FIETS", "DE_IPV_HET", "DE_ONVERWACHT");

    private final JLanguageTool languageTool;

    // LanguageTool aanmaken is zwaar (ongeveer 2 seconden). Omdat een @Service een singleton is,
    // gebeurt dit maar één keer bij het opstarten en niet bij elk verzoek.
    public LanguageToolService() {
        this.languageTool = new JLanguageTool(Languages.getLanguageForShortCode("nl"));

        /* LanguageTool heeft een regel die elke zin met een hoofdletter wil laten beginnen.
           Dat is niet handig voor de fragmenten die ik controleer,
           want die zijn vaak geen volledige zinnen. Daarom zet ik die regel uit. */
        languageTool.disableRule("UPPERCASE_SENTENCE_START");
        controleer("Opwarmen.");
    }

    // JLanguageTool is niet thread-safe. Er is maar één instantie voor alle gebruikers,
    // dus met synchronized kan maar één verzoek tegelijk de controle doen.
    public synchronized List<LanguageToolFout> controleer(String tekst) {
        List<LanguageToolFout> fouten = new ArrayList<>();
        if (tekst == null || tekst.isBlank()) {
            return fouten;
        }

        List<RuleMatch> matches;
        try {
            matches = languageTool.check(tekst);
        } catch (IOException e) {
            throw new UncheckedIOException("LanguageTool kon de tekst niet controleren", e);
        }

        for (RuleMatch match : matches) {
            if (!LIDWOORD_REGELS.contains(match.getRule().getId())) {
                continue;
            }
            String fragment = tekst.substring(match.getFromPos(), match.getToPos());
            // Alle verbeteringen tonen, want de eerste is niet altijd de beste
            // (bij "de meisje" is dat gewoon "meisje"). De lijst kan ook leeg zijn.
            List<String> lijst = match.getSuggestedReplacements();
            String suggesties = lijst.isEmpty() ? null : String.join(" / ", lijst);
            // De uitleg kan tags bevatten, bv. "Bij huis hoort meestal <suggestion>het</suggestion>".
            // Die halen we weg, anders staan ze letterlijk op de pagina.
            String uitleg = match.getMessage().replaceAll("</?suggestion>", "");
            fouten.add(new LanguageToolFout(fragment, uitleg, suggesties));
        }
        return fouten;
    }
}
