package ms.dev.dehet.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void legeInvoerToontMeldingEnGeenCrash() throws Exception {
        mockMvc.perform(post("/tel").param("tekst", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Typ eerst een tekst in")));
    }

    @Test
    void tekstBlijftStaanEnResultaatWordtGetoond() throws Exception {
        mockMvc.perform(post("/tel").param("tekst", "de kat en het huis en de hond"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(">de kat en het huis en de hond</textarea>")))
                .andExpect(content().string(containsString("Winnaar: <strong>de</strong>")));
    }
}
