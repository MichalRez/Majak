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

    // Stav, do ktereho se lze dostat normalni hrou: ukol splnen, dvere odemcene, proud zapnuty, hrac ve vezi.
    private HerniStav pokrocilaHra() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        Hrac hrac = stav.getHrac();
        hrac.pridejPredmet(stav.najdiPredmet("denik"));
        hrac.odeber("denik");
        hrac.pridejPredmet(stav.najdiPredmet("klic"));
        stav.getUkolStrazce().spln();
        stav.setDvereOdemcene(true);
        hrac.pridejPredmet(stav.najdiPredmet("pojistka"));
        hrac.odeber("pojistka");
        stav.setProudZapnuty(true);
        hrac.setPozice(TypLokality.VEZ);
        return stav;
    }

    // Ulozi platny stav a v souboru prepise jeden radek -> overujeme, ze nacteni upraveny soubor odmitne.
    private Path ulozAPrepis(HerniStav stav, String puvodni, String novy) throws IOException {
        Path soubor = slozka.resolve("save.txt");
        new UkladaniHry().uloz(stav, soubor);
        String obsah = Files.readString(soubor, StandardCharsets.UTF_8);
        assertTrue(obsah.contains(puvodni + "\n"), "v ulozene hre chybi radek " + puvodni);
        Files.writeString(soubor, obsah.replace(puvodni + "\n", novy + "\n"), StandardCharsets.UTF_8);
        return soubor;
    }

    private void nactiSChybou(Path soubor, String ocekavanaZprava) {
        IOException chyba = assertThrows(IOException.class, () -> new UkladaniHry().nacti(soubor));
        assertTrue(chyba.getMessage().contains(ocekavanaZprava), "neocekavana chyba: " + chyba.getMessage());
    }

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
        HerniStav stav = pokrocilaHra();
        Path soubor = slozka.resolve("save.txt");
        UkladaniHry ukladani = new UkladaniHry();
        ukladani.uloz(stav, soubor);
        HerniStav nacteny = ukladani.nacti(soubor);
        assertTrue(nacteny.isDvereOdemcene());
        assertTrue(nacteny.isProudZapnuty());
        assertEquals(TypLokality.VEZ, nacteny.getHrac().getPozice());
        assertEquals("SPLNENY", nacteny.getUkolStrazce().getStav());
        assertTrue(nacteny.getHrac().maPredmet("klic"));
        assertEquals("SPOTREBOVANO", nacteny.najdiPredmet("denik").getUmisteni());
        assertEquals("SPOTREBOVANO", nacteny.najdiPredmet("pojistka").getUmisteni());
    }

    @Test
    void ulozeniObnoviPolozenyPredmet() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.getHrac().setPozice(TypLokality.SKLAD);
        assertTrue(stav.getHrac().vezmi(stav.najdiPredmet("denik")));
        stav.getHrac().setPozice(TypLokality.PRISTAV);
        assertTrue(stav.getHrac().poloz("denik"));
        Path soubor = slozka.resolve("save.txt");
        UkladaniHry ukladani = new UkladaniHry();
        ukladani.uloz(stav, soubor);
        HerniStav nacteny = ukladani.nacti(soubor);
        assertEquals("PRISTAV", nacteny.najdiPredmet("denik").getUmisteni());
        assertFalse(nacteny.getHrac().maPredmet("denik"));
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

    @Test
    void odmitneNeznamouPolozku() throws IOException {
        // napr. save ze stare verze hry, ktera ukladala i "svetlo"
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "proud=false", "proud=false\nsvetlo=false"),
                "neočekávaný počet");
    }

    @Test
    void ulozenaHraObsahujeJenMenitelneStavy() throws IOException {
        Path soubor = slozka.resolve("save.txt");
        new UkladaniHry().uloz(pokrocilaHra(), soubor);
        String obsah = Files.readString(soubor, StandardCharsets.UTF_8);
        assertFalse(obsah.contains("svetlo="));
        assertFalse(obsah.contains("mrtvy="));
        assertFalse(obsah.contains("alternativniKonec="));
    }

    @Test
    void odmitneKlicBezSplnenehoUkolu() throws IOException {
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "predmet.klic=NEZISKANY", "predmet.klic=INVENTAR"),
                "Stav úkolu");
    }

    @Test
    void odmitnePredanyDenikBezSplnenehoUkolu() throws IOException {
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "predmet.denik=SKLAD", "predmet.denik=SPOTREBOVANO"),
                "Stav úkolu");
    }

    @Test
    void odmitneOdemceneDvereBezKlice() throws IOException {
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "dvere=false", "dvere=true"), "bez klíče");
    }

    @Test
    void odmitneProudBezPojistky() throws IOException {
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "proud=false", "proud=true"), "Stav proudu");
    }

    @Test
    void odmitneVlozenouPojistkuBezProudu() throws IOException {
        HerniStav stav = pokrocilaHra();
        stav.getHrac().setPozice(TypLokality.DILNA);
        nactiSChybou(ulozAPrepis(stav, "proud=true", "proud=false"), "Stav proudu");
    }

    @Test
    void odmitneSpotrebovanyBeznyPredmet() throws IOException {
        nactiSChybou(ulozAPrepis(HerniStav.novaHra(), "predmet.revolver=DILNA", "predmet.revolver=SPOTREBOVANO"),
                "nemohl být spotřebován");
    }
}
