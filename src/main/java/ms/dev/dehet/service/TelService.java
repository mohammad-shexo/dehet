package ms.dev.dehet.service;

import ms.dev.dehet.model.TelResultaat;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelService {

    // \b = woordgrens, zodat "hetzelfde" en "deur" niet meetellen.
    // CASE_INSENSITIVE: "De" en "HET" tellen ook mee.
    // UNICODE_CHARACTER_CLASS: letters als é en ë gelden als letters voor \b.
    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS;
    private static final Pattern DE = Pattern.compile("\\bde\\b", FLAGS);
    private static final Pattern HET = Pattern.compile("\\bhet\\b", FLAGS);

    public TelResultaat tel(String tekst) {
        if (tekst == null || tekst.isBlank()) {
            return new TelResultaat(0, 0);
        }
        return new TelResultaat(telTreffers(DE, tekst), telTreffers(HET, tekst));
    }

    private int telTreffers(Pattern pattern, String tekst) {
        Matcher matcher = pattern.matcher(tekst);
        int aantal = 0;
        while (matcher.find()) {
            aantal++;
        }
        return aantal;
    }
}
