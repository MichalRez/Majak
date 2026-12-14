package majak;

import java.io.IOException;
import java.util.ArrayList;

// Spolecna data rozehrane hry. Tridy ostatnich clenu pracuji se stejnym stavem.
public class HerniStav {
    private final Hrac hrac = new Hrac();
    private final ArrayList<Predmet> predmety;
    private final Ukol ukolStrazce = new Ukol("Vrať deník strážci");
    private boolean dvereOdemcene;
    private boolean proudZapnuty;
    private boolean svetloZapnute;
    private boolean mrtvy;
    private boolean alternativniKonec;

    public HerniStav(ArrayList<Predmet> predmety) {
        this.predmety = predmety;
    }

    public static HerniStav novaHra() throws IOException {
        return new HerniStav(new NacitatPredmety().nacti("predmety.txt"));
    }

    public Hrac getHrac() { return hrac; }
    public Ukol getUkolStrazce() { return ukolStrazce; }
    public ArrayList<Predmet> getPredmety() { return new ArrayList<>(predmety); }

    // Predmet se hleda podle ID z predmety.txt, napr. "varic" nebo "lahev rumu".
    public Predmet najdiPredmet(String id) {
        for (Predmet predmet : predmety) {
            if (predmet.getId().equalsIgnoreCase(id)) return predmet;
        }
        return null;
    }

    public boolean isDvereOdemcene() { return dvereOdemcene; }
    public void setDvereOdemcene(boolean hodnota) { dvereOdemcene = hodnota; }
    public boolean isProudZapnuty() { return proudZapnuty; }
    public void setProudZapnuty(boolean hodnota) { proudZapnuty = hodnota; }
    public boolean isSvetloZapnute() { return svetloZapnute; }
    public void setSvetloZapnute(boolean hodnota) { svetloZapnute = hodnota; }
    public boolean isMrtvy() { return mrtvy; }
    public void setMrtvy(boolean hodnota) { mrtvy = hodnota; }
    public boolean isAlternativniKonec() { return alternativniKonec; }
    public void setAlternativniKonec(boolean hodnota) { alternativniKonec = hodnota; }

    // Hra konci rozsvicenim majaku nebo alternativnim koncem se svetlici.
    public boolean jeKonecHry() { return svetloZapnute || alternativniKonec; }
}
