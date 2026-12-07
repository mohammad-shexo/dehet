package ms.dev.dehet.controller;

import ms.dev.dehet.model.LanguageToolFout;
import ms.dev.dehet.model.LidwoordFout;
import ms.dev.dehet.model.TelResultaat;
import ms.dev.dehet.service.LanguageToolService;
import ms.dev.dehet.service.LidwoordControleService;
import ms.dev.dehet.service.TelService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DeHetController {

    private final TelService telService;
    private final LidwoordControleService lidwoordControleService;
    private final LanguageToolService languageToolService;

    // Constructor-injectie: Spring geeft hier zelf de service-beans mee.
    // Bij één constructor is @Autowired niet nodig.
    public DeHetController(TelService telService, LidwoordControleService lidwoordControleService,
                           LanguageToolService languageToolService) {
        this.telService = telService;
        this.lidwoordControleService = lidwoordControleService;
        this.languageToolService = languageToolService;
    }

    @GetMapping("/")
    public String toonFormulier() {
        return "index";
    }

    @PostMapping("/tel")
    public String tel(@RequestParam(name = "tekst", defaultValue = "") String tekst, Model model) {
        // Tekst altijd terugsturen, zodat hij in het tekstvak blijft staan.
        model.addAttribute("tekst", tekst);

        if (tekst.isBlank()) {
            model.addAttribute("fout", "Typ eerst een tekst in voordat je op Tel klikt.");
            return "index";
        }

        TelResultaat resultaat = telService.tel(tekst);
        model.addAttribute("resultaat", resultaat);

        List<LidwoordFout> fouten = lidwoordControleService.controleer(tekst);
        model.addAttribute("fouten", fouten);

        List<LanguageToolFout> languageToolFouten = languageToolService.controleer(tekst);
        model.addAttribute("languageToolFouten", languageToolFouten);
        return "index";
    }
}
