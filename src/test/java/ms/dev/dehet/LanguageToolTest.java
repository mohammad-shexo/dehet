package ms.dev.dehet;

import org.junit.jupiter.api.Test;
import org.languagetool.JLanguageTool;
import org.languagetool.Languages;
import org.languagetool.rules.RuleMatch;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class LanguageToolTest {
    @Test
    void vindtFoutLidwoord() throws IOException {
        JLanguageTool lt = new JLanguageTool(Languages.getLanguageForShortCode("nl"));
        List<RuleMatch> matches = lt.check("Het auto");

        for (RuleMatch m : matches) {
            System.out.println("beginpositie van de fout in de tekst: "+m.getFromPos()+"\n"+
            "eindpositie "+m.getToPos()+"\n"+
            "uitleg in het Nederlands: "+m.getMessage()+"\n"+
            "lijst met verbeteringen: "+m.getSuggestedReplacements()+"\n"+
            "ID van de regel, handig om te filteren: "+m.getRule().getId());

        }

        assertFalse(matches.isEmpty(), "LanguageTool zou een fout moeten vinden");
    }
}
