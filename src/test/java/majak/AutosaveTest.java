package majak;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class AutosaveTest {
    @TempDir Path slozka;
    private Path autosave;
    private HerniSvet hra;

    @BeforeEach
    void pripravHru() throws IOException {
        autosave = slozka.resolve("autosave.txt");
        hra = new HerniSvet(slozka.resolve("ulozena_hra.txt"), autosave);
    }

    @Test
    void tahZmeniciStavSeUlozi() throws IOException {
        hra.provedPrikaz("jdi zapad");
        assertTrue(Files.exists(autosave));
        assertEquals(TypLokality.SKLAD, new UkladaniHry().nacti(autosave).getHrac().getPozice());
    }

    @Test
    void prikazBezZmenyNeuklada() {
        hra.provedPrikaz("prohledni");
        hra.provedPrikaz("inventar");
        assertFalse(Files.exists(autosave));
    }

    @Test
    void nactiAutosaveObnoviHru() {
        hra.provedPrikaz("jdi zapad");
        hra.provedPrikaz("vezmi denik");
        hra.provedPrikaz("nova");
        assertEquals(TypLokality.PRISTAV, hra.getStav().getHrac().getPozice());

        String vysledek = hra.provedPrikaz("nacti autosave");
        assertTrue(vysledek.startsWith("Hra nactena z autosave."));
        assertEquals(TypLokality.SKLAD, hra.getStav().getHrac().getPozice());
        assertTrue(hra.getStav().getHrac().maPredmet("denik"));
    }

    @Test
    void smrtNeprepiseAutosave() throws IOException {
        hra.provedPrikaz("jdi sever");
        hra.provedPrikaz("vezmi lahev rumu");
        String vysledek = hra.provedPrikaz("pouzij lahev rumu");
        assertTrue(vysledek.contains("Zemrel jsi"));

        // v autosave zustal stav tesne pred smrti
        HerniStav ulozeny = new UkladaniHry().nacti(autosave);
        assertEquals(TypLokality.DOMEK, ulozeny.getHrac().getPozice());
        assertTrue(ulozeny.getHrac().maPredmet("lahev rumu"));
    }

    @Test
    void chybejiciAutosaveVratiChybu() {
        assertTrue(hra.provedPrikaz("nacti autosave").startsWith("Hru nelze nacist"));
    }
}
