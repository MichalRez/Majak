package majak;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class HerniSvetTest {
    @TempDir Path slozka;
    private HerniSvet hra;

    @BeforeEach
    void pripravHru() throws IOException {
        hra = new HerniSvet(slozka.resolve("ulozena_hra.txt"), slozka.resolve("autosave.txt"));
    }

    @Test
    void pohybPodleNazvuLokality() {
        hra.provedPrikaz("jdi sklad");
        assertEquals(TypLokality.SKLAD, hra.getStav().getHrac().getPozice());
        hra.provedPrikaz("jdi pristav");
        assertEquals(TypLokality.PRISTAV, hra.getStav().getHrac().getPozice());
    }

    @Test
    void ctyriHlavniLokalityJsouPropojeneMeziSebou() {
        hra.provedPrikaz("jdi sklad");
        hra.provedPrikaz("jdi domek");
        assertEquals(TypLokality.DOMEK, hra.getStav().getHrac().getPozice());
        hra.provedPrikaz("jdi dilna");
        assertEquals(TypLokality.DILNA, hra.getStav().getHrac().getPozice());
        hra.provedPrikaz("jdi sklad");
        assertEquals(TypLokality.SKLAD, hra.getStav().getHrac().getPozice());
    }

    @Test
    void uvodSeUkazeJenPriNoveHre() {
        assertTrue(hra.provedPrikaz("nova").contains("Jsi strážcův pomocník"));
        hra.provedPrikaz("jdi sklad");
        assertFalse(hra.provedPrikaz("jdi pristav").contains("Jsi strážcův pomocník"));
    }

    @Test
    void nelzeJitDoNesousedniLokality() {
        assertEquals("Odsud se tam přímo nedostaneš.", hra.provedPrikaz("jdi strojovna"));
        assertEquals("Takové místo neznám.", hra.provedPrikaz("jdi mesic"));
        assertEquals(TypLokality.PRISTAV, hra.getStav().getHrac().getPozice());
    }

    @Test
    void zamceneDvereZastaviHrace() {
        hra.provedPrikaz("jdi dilna");
        assertEquals("Dveře do strojovny jsou zamčené.", hra.provedPrikaz("jdi strojovna"));
        assertEquals(TypLokality.DILNA, hra.getStav().getHrac().getPozice());
    }

    @Test
    void sebraniNebezpecnehoPredmetuVratiNaStart() {
        hra.provedPrikaz("jdi sklad");
        hra.provedPrikaz("vezmi denik");
        hra.provedPrikaz("jdi pristav");
        String vysledek = hra.provedPrikaz("vezmi musle");
        assertTrue(vysledek.contains("Zemřel jsi"));
        // po smrti zacina uplne nova hra: prazdny inventar, musle zase lezi v pristavu
        assertTrue(hra.getStav().getHrac().getInventar().isEmpty());
        assertEquals("PRISTAV", hra.getStav().najdiPredmet("musle").getUmisteni());
        assertEquals("SKLAD", hra.getStav().najdiPredmet("denik").getUmisteni());
    }

    @Test
    void zapalovacZabijeJenVeSkladu() {
        hra.provedPrikaz("jdi dilna");
        hra.provedPrikaz("vezmi zapalovac");
        assertTrue(hra.provedPrikaz("pouzij zapalovac").contains("Nic se nestane"));
        assertTrue(hra.getStav().getHrac().maPredmet("zapalovac"));
        hra.provedPrikaz("jdi pristav");
        hra.provedPrikaz("jdi sklad");
        assertTrue(hra.provedPrikaz("pouzij zapalovac").contains("Zemřel jsi"));
        assertEquals(TypLokality.PRISTAV, hra.getStav().getHrac().getPozice());
    }

    @Test
    void bateriePotrebujeCilRozvadec() {
        hra.provedPrikaz("jdi dilna");
        hra.provedPrikaz("vezmi baterie");
        assertEquals("Musíš zadat i cíl použití.", hra.provedPrikaz("pouzij baterie"));
        assertEquals("Rozvaděč zde není.", hra.provedPrikaz("pouzij baterie rozvadec"));
        assertTrue(hra.getStav().getHrac().maPredmet("baterie"));
    }

    @Test
    void predmetSeBerePodleId() {
        hra.provedPrikaz("jdi sklad");
        assertEquals("Sebral jsi: Deník strážce.", hra.provedPrikaz("vezmi denik"));
    }

    @Test
    void napovedaUkazujeMoznostiVLokalite() {
        hra.provedPrikaz("jdi dilna");
        String napoveda = hra.provedPrikaz("napoveda");
        assertTrue(napoveda.contains("jdi pristav"));
        assertFalse(napoveda.contains("jdi strojovna"));
        assertTrue(napoveda.contains("vezmi pojistka"));
    }

    @Test
    void svetliceUkonciHruBezRestartu() {
        hra.getStav().setDvereOdemcene(true);
        hra.getStav().setProudZapnuty(true);
        hra.getStav().getHrac().setPozice(TypLokality.VEZ);
        hra.provedPrikaz("vezmi svetlice");
        String vysledek = hra.provedPrikaz("pouzij svetlice");
        assertTrue(vysledek.contains("ALTERNATIVNÍ KONEC"));
        assertFalse(vysledek.contains("Začínáš znovu"));
        assertTrue(hra.getStav().jeKonecHry());
        assertEquals(TypLokality.VEZ, hra.getStav().getHrac().getPozice());
    }

    @Test
    void prikazBezArgumentuSDalsimSlovem() {
        assertEquals("Příkaz 'inventar' se píše bez dalších slov.", hra.provedPrikaz("inventar xyz"));
    }

    @Test
    void strojovnaMaJinyPopisSProudem() {
        hra.getStav().setDvereOdemcene(true);
        hra.getStav().getHrac().setPozice(TypLokality.STROJOVNA);
        assertTrue(hra.prohledni().contains("chybí jedna pojistka"));
        hra.getStav().setProudZapnuty(true);
        assertFalse(hra.prohledni().contains("chybí jedna pojistka"));
        assertTrue(hra.prohledni().contains("generátor tiše hučí"));
    }

    @Test
    void dlouhyTextSeZalomiMeziSlovy() {
        assertEquals("jedna dva\ntri ctyri", HerniSvet.zalomText("jedna dva tri ctyri", 10));
        // kratke radky i odsazeni zustanou beze zmeny
        assertEquals("   * jdi sklad\nVychody: pristav", HerniSvet.zalomText("   * jdi sklad\nVychody: pristav", 20));
    }

    @Test
    void zadnyRadekPopisuNeniDelsiNez80Znaku() {
        hra.provedPrikaz("jdi domek");
        for (String radek : HerniSvet.zalomText(hra.prohledni(), 80).split("\n")) {
            assertTrue(radek.length() <= 80, "prilis dlouhy radek: " + radek);
        }
    }
}
