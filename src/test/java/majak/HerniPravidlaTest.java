package majak;

import majak.HerniPravidla;
import majak.HerniStav;
import majak.TypLokality;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

public class HerniPravidlaTest {
    @Test
    void strazceDaKlicJenJednou() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        HerniPravidla pravidla = new HerniPravidla();
        stav.getHrac().setPozice(TypLokality.SKLAD);
        stav.getHrac().vezmi(stav.najdiPredmet("denik"));
        stav.getHrac().setPozice(TypLokality.DOMEK);
        assertTrue(pravidla.pouzij(stav, "denik strazce").contains("klíč"));
        assertTrue(stav.getHrac().maPredmet("klic"));
        assertFalse(stav.getHrac().maPredmet("denik"));
        assertEquals("SPLNENY", stav.getUkolStrazce().getStav());
        assertEquals("Deník jsi už předal.", pravidla.pouzij(stav, "denik strazce"));
        assertEquals(1, stav.getHrac().getInventar().size());
    }

    @Test
    void dvereNeotevruBezKlice() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.getHrac().setPozice(TypLokality.DILNA);
        assertEquals("Tento předmět nemáš.", new HerniPravidla().pouzij(stav, "klic dvere"));
        assertFalse(stav.isDvereOdemcene());
    }

    @Test
    void pojistkaZapneProudAJednouSeSpotrebuje() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.getHrac().setPozice(TypLokality.DILNA);
        stav.getHrac().vezmi(stav.najdiPredmet("pojistka"));
        stav.getHrac().setPozice(TypLokality.STROJOVNA);
        HerniPravidla pravidla = new HerniPravidla();
        pravidla.pouzij(stav, "pojistka rozvadec");
        assertTrue(stav.isProudZapnuty());
        assertFalse(stav.getHrac().maPredmet("pojistka"));
        assertEquals("Proud už funguje.", pravidla.pouzij(stav, "pojistka rozvadec"));
    }

    @Test
    void svetloNezapnuMimoVez() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        assertFalse(stav.isSvetloZapnute());
        new HerniPravidla().aktivujSvetlo(stav);
        assertFalse(stav.isSvetloZapnute());
    }

    @Test
    void svetliceUkonciHruAlternativnimKoncem() throws IOException {
        HerniStav stav = HerniStav.novaHra();
        stav.getHrac().setPozice(TypLokality.VEZ);
        stav.getHrac().vezmi(stav.najdiPredmet("svetlice"));
        String odpoved = new HerniPravidla().pouzij(stav, "svetlice");
        assertTrue(odpoved.contains("ALTERNATIVNÍ KONEC"));
        // hrac se nevraci na start, hra konci
        assertFalse(stav.isMrtvy());
        assertTrue(stav.isAlternativniKonec());
        assertTrue(stav.jeKonecHry());
        assertFalse(stav.isSvetloZapnute());
    }
}