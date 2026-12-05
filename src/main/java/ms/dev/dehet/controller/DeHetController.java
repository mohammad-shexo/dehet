package ms.dev.dehet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DeHetController {
    @GetMapping("/")
    public String index(){
        return "index"; // for testing
    }
}
