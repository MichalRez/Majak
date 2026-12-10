package majak;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.HashMap;

public class UkladaniHry {
    // Zapisujeme nejprve do pomocneho souboru, abychom neznicili stary save.
    public void uloz(HerniStav stav, Path soubor) throws IOException {
        String obsah = prevedNaText(stav);
        Path docasny = soubor.resolveSibling(soubor.getFileName() + ".tmp");
        try {
            Files.writeString(docasny, obsah, StandardCharsets.UTF_8);
            try {
                Files.move(docasny, soubor, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(docasny, soubor, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(docasny);
        }
    }

    // Textova podoba stavu; autosave podle ni pozna, jestli se od minula neco zmenilo.
    public String prevedNaText(HerniStav stav) {
        StringBuilder obsah = new StringBuilder();
        obsah.append("pozice=").append(stav.getHrac().getPozice()).append("\n");
        obsah.append("dvere=").append(stav.isDvereOdemcene()).append("\n");
        obsah.append("proud=").append(stav.isProudZapnuty()).append("\n");
        obsah.append("svetlo=").append(stav.isSvetloZapnute()).append("\n");
        obsah.append("mrtvy=").append(stav.isMrtvy()).append("\n");
        obsah.append("alternativniKonec=").append(stav.isAlternativniKonec()).append("\n");
        obsah.append("ukol=").append(stav.getUkolStrazce().getStav()).append("\n");
        for (Predmet predmet : stav.getPredmety()) {
            obsah.append("predmet.").append(predmet.getId()).append("=")
                    .append(predmet.getUmisteni()).append("\n");
        }
        return obsah.toString();
    }

    public HerniStav nacti(Path soubor) throws IOException {
        if (!Files.isRegularFile(soubor)) throw new IOException("Ulozena hra neexistuje.");
        HashMap<String, String> hodnoty = new HashMap<>();
        for (String radek : Files.readAllLines(soubor, StandardCharsets.UTF_8)) {
            if (radek.isBlank()) continue;
            int rovnitko = radek.indexOf('=');
            if (rovnitko < 1) throw new IOException("Chybny radek ulozene hry.");
            String klic = radek.substring(0, rovnitko);
            String hodnota = radek.substring(rovnitko + 1);
            if (hodnoty.putIfAbsent(klic, hodnota) != null) {
                throw new IOException("Duplicitni polozka: " + klic);
            }
        }

        // Nacita se do NOVEHO stavu; pri chybe dosavadni hra zustane beze zmeny.
        HerniStav stav = HerniStav.novaHra();
        try {
            stav.getHrac().setPozice(TypLokality.valueOf(povinne(hodnoty, "pozice")));
            stav.setDvereOdemcene(precistBoolean(hodnoty, "dvere"));
            stav.setProudZapnuty(precistBoolean(hodnoty, "proud"));
            stav.setSvetloZapnute(precistBoolean(hodnoty, "svetlo"));
            stav.setMrtvy(precistBoolean(hodnoty, "mrtvy"));
            stav.setAlternativniKonec(precistBoolean(hodnoty, "alternativniKonec"));
            stav.getUkolStrazce().setStav(povinne(hodnoty, "ukol"));
            for (Predmet predmet : stav.getPredmety()) {
                String umisteni = povinne(hodnoty, "predmet." + predmet.getId());
                if (umisteni.equals("INVENTAR")) {
                    stav.getHrac().pridejPredmet(predmet);
                } else {
                    predmet.setUmisteni(umisteni);
                }
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Neplatna data ulozene hry.", e);
        }
        // Kontrola, ze soubor neobsahuje cizi polozky ani neplatny stav sveta.
        if (hodnoty.size() != 7 + stav.getPredmety().size()) {
            throw new IOException("Ulozena hra ma neocekavany pocet polozek.");
        }
        // Po smrti se hra hned restartuje a po rozsviceni majaku konci,
        // takze takovy stav nemuze v radne ulozene hre nikdy byt.
        if (stav.isMrtvy() || stav.isAlternativniKonec() || stav.isSvetloZapnute()) {
            throw new IOException("Ulozena hra obsahuje jiz skoncenou hru.");
        }
        if (stav.getHrac().getPozice() == TypLokality.VEZ && !stav.isProudZapnuty()) {
            throw new IOException("Nelze byt ve vezi bez proudu.");
        }
        if ((stav.getHrac().getPozice() == TypLokality.STROJOVNA
                || stav.getHrac().getPozice() == TypLokality.VEZ) && !stav.isDvereOdemcene()) {
            throw new IOException("Nelze byt za zamcenymi dvermi.");
        }
        zkontrolujPredmety(stav);
        return stav;
    }

    // Stav ukolu, dveri a proudu musi odpovidat tomu, kde jsou predmety.
    private void zkontrolujPredmety(HerniStav stav) throws IOException {
        for (Predmet predmet : stav.getPredmety()) {
            String id = predmet.getId();
            if (predmet.getUmisteni().equals("SPOTREBOVANO") && !id.equals("denik") && !id.equals("pojistka")) {
                throw new IOException("Predmet nemohl byt spotrebovan: " + id);
            }
            if (predmet.getUmisteni().equals("NEZISKANY") && !id.equals("klic")) {
                throw new IOException("Predmet nemuze byt neziskany: " + id);
            }
        }
        boolean ukolSplneny = stav.getUkolStrazce().getStav().equals("SPLNENY");
        boolean denikPredany = stav.najdiPredmet("denik").getUmisteni().equals("SPOTREBOVANO");
        boolean klicZiskany = !stav.najdiPredmet("klic").getUmisteni().equals("NEZISKANY");
        boolean pojistkaVlozena = stav.najdiPredmet("pojistka").getUmisteni().equals("SPOTREBOVANO");

        // Denik se preda strazci a ten za nej hned da klic -> vse nastane najednou.
        if (ukolSplneny != denikPredany || ukolSplneny != klicZiskany) {
            throw new IOException("Stav ukolu nesouhlasi s predmety.");
        }
        if (stav.isDvereOdemcene() && !klicZiskany) {
            throw new IOException("Dvere nemohou byt odemcene bez klice.");
        }
        if (stav.isProudZapnuty() != pojistkaVlozena) {
            throw new IOException("Stav proudu nesouhlasi s pojistkou.");
        }
    }

    private String povinne(HashMap<String, String> hodnoty, String klic) throws IOException {
        String hodnota = hodnoty.get(klic);
        if (hodnota == null || hodnota.isEmpty()) throw new IOException("Chybi polozka: " + klic);
        return hodnota;
    }

    private boolean precistBoolean(HashMap<String, String> hodnoty, String klic) throws IOException {
        String text = povinne(hodnoty, klic);
        if (!text.equals("true") && !text.equals("false")) {
            throw new IOException("Neplatna pravdivostni hodnota: " + klic);
        }
        return Boolean.parseBoolean(text);
    }
}
