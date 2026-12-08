package majak;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class UkladaniHry {
    // Zapisujeme nejprve do pomocneho souboru, abychom neznicili stary save.
    public void uloz(HerniStav stav, Path soubor) throws IOException {
        String obsah = "pozice=" + stav.getHrac().getPozice() + "\n"
                + "dvere=" + stav.isDvereOdemcene() + "\n"
                + "proud=" + stav.isProudZapnuty() + "\n"
                + "svetlo=" + stav.isSvetloZapnute() + "\n"
                + "ukol=" + stav.getUkolStrazce().getStav() + "\n";
        Path docasny = soubor.resolveSibling(soubor.getFileName() + ".tmp");
        Files.writeString(docasny, obsah, StandardCharsets.UTF_8);
        Files.move(docasny, soubor, StandardCopyOption.REPLACE_EXISTING);
    }

    public HerniStav nacti(Path soubor) throws IOException {
        throw new IOException("Nacitani jeste neni hotove.");
    }
}
