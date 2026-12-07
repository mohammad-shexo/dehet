package ms.dev.dehet.controller;

import ms.dev.dehet.model.LanguageToolFout;
import ms.dev.dehet.model.LidwoordFout;
import ms.dev.dehet.model.TelResultaat;
import ms.dev.dehet.service.LanguageToolService;
import ms.dev.dehet.service.LidwoordControleService;
import ms.dev.dehet.service.TelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// @WebMvcTest laadt alleen de web-laag: deze controller, Thymeleaf en MockMvc.
// De echte services (en dus LanguageTool en gender.tsv) worden niet geladen, daarom is de test snel.
@WebMvcTest(DeHetController.class)
class DeHetControllerTest {

    private static final String TEKST = "de kat en het huis en de huis";

    @Autowired
    private MockMvc mockMvc;

    // @MockitoBean zet een nep-versie van de service in Spring. In elke test bepalen we zelf wat die teruggeeft.
    @MockitoBean
    private TelService telService;

    @MockitoBean
    private LidwoordControleService lidwoordControleService;

    @MockitoBean
    private LanguageToolService languageToolService;

    // Vaste antwoorden voor de mocks.
    private final TelResultaat resultaat = new TelResultaat(2, 1);
    private final List<LidwoordFout> fouten = List.of(new LidwoordFout("de", "huis", "het", 6));
    private final List<LanguageToolFout> languageToolFouten =
            List.of(new LanguageToolFout("het auto", "Uitleg van LanguageTool", "de auto"));

    private void mocksInstellen() {
        when(telService.tel(TEKST)).thenReturn(resultaat);
        when(lidwoordControleService.controleer(TEKST)).thenReturn(fouten);
        when(languageToolService.controleer(TEKST)).thenReturn(languageToolFouten);
    }

    @Test
    @DisplayName("GET / toont de pagina index")
    void formulierTonen() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    @DisplayName("POST /tel met tekst zet de resultaten van alle services in het model")
    void tekstVerwerken() throws Exception {
        mocksInstellen();

        mockMvc.perform(post("/tel").param("tekst", TEKST))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("tekst", TEKST))
                .andExpect(model().attribute("resultaat", resultaat))
                .andExpect(model().attribute("fouten", fouten))
                .andExpect(model().attribute("languageToolFouten", languageToolFouten));
    }

    @Test
    @DisplayName("POST /tel met lege tekst geeft een melding en roept geen service aan")
    void legeTekst() throws Exception {
        mockMvc.perform(post("/tel").param("tekst", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("fout", "Typ eerst een tekst in voordat je op Tel klikt."))
                .andExpect(model().attributeDoesNotExist("resultaat", "fouten", "languageToolFouten"));

        verifyNoInteractions(telService, lidwoordControleService, languageToolService);
    }

    @Test
    @DisplayName("De pagina toont de tekst, de winnaar en de resultaten van beide controles")
    void paginaWordtGetoond() throws Exception {
        mocksInstellen();

        mockMvc.perform(post("/tel").param("tekst", TEKST))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(">" + TEKST + "</textarea>")))
                .andExpect(content().string(containsString("Winnaar: <strong>de</strong>")))
                .andExpect(content().string(containsString("het huis")))
                .andExpect(content().string(containsString("de auto")));
    }
}
