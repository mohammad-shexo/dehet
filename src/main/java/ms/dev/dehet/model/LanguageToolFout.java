package ms.dev.dehet.model;

/**
 * Eén fout lidwoord dat LanguageTool gevonden heeft.
 * fragment    = het stuk tekst met de fout, bv. "het auto".
 * uitleg      = de uitleg van LanguageTool in het Nederlands.
 * suggesties  = alle verbeteringen van LanguageTool, gescheiden door " / "
 *               (bv. "meisje / het meisje / dat meisje / dit meisje"), of null als er geen zijn.
 */
public record LanguageToolFout(String fragment, String uitleg, String suggesties) {
}
