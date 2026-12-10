package majak;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class UkladaniHryTest {
    @TempDir Path slozka;

    @Test
    void ulozeniObnoviPoziciAInventar() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.getHrac().setPozice(TypLokality.SKLAD);
        assertTrue(stav.getHrac().vezmi(stav.najdiPredmet("denik")));
        stav.getUkolStrazce().aktivuj();
        Path soubor = slozka.resolve("save.txt");
        UkladaniHry ukladani = new UkladaniHry();
        ukladani.uloz(stav, soubor);
        HerniStav nacteny = ukladani.nacti(soubor);
        assertEquals(TypLokality.SKLAD, nacteny.getHrac().getPozice());
        assertTrue(nacteny.getHrac().maPredmet("denik"));
        assertEquals("INVENTAR", nacteny.najdiPredmet("denik").getUmisteni());
        assertEquals("AKTIVNI", nacteny.getUkolStrazce().getStav());
    }

    @Test
    void ulozeniObnoviOdemceneDvereAProud() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.setDvereOdemcene(true);
        stav.setProudZapnuty(true);
        stav.getHrac().setPozice(TypLokality.VEZ);
        Path soubor = slozka.resolve("save.txt");
        UkladaniHry ukladani = new UkladaniHry();
        ukladani.uloz(stav, soubor);
        HerniStav nacteny = ukladani.nacti(soubor);
        assertTrue(nacteny.isDvereOdemcene());
        assertTrue(nacteny.isProudZapnuty());
        assertEquals(TypLokality.VEZ, nacteny.getHrac().getPozice());
    }

    @Test
    void chybnySouborVyvolaVyjimku() throws IOException {
        Path soubor = slozka.resolve("chybny.txt");
        Files.writeString(soubor, "pozice=NEEXISTUJE\n", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new UkladaniHry().nacti(soubor));
    }

    @Test
    void chybejiciSaveVyvolaVyjimku() {
        assertThrows(IOException.class, () -> new UkladaniHry().nacti(slozka.resolve("neni.txt")));
    }
}
