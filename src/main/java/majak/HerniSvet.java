package majak;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class HerniSvet {
    private static final String MENU = "Zadej 'nova', 'nacti', 'nacti autosave' nebo 'konec'.";
    // Prikazy, po kterych se autosave nedela: jen nacitaji/zakladaji hru, nebo ji ukoncuji.
    private static final Set<String> BEZ_AUTOSAVE = Set.of("nova", "nacti", "nacti autosave", "uloz", "konec");
    // Prikazy, ktere se pisou bez dalsich slov.
    private static final Set<String> BEZ_ARGUMENTU = Set.of("nova", "uloz", "prohledni", "inventar",
            "ukoly", "prikazy", "napoveda", "konec");
    private static final String ODDELOVAC = "\n---------------\n";
    // Uvodni text se ukaze jen jednou, na zacatku nove hry (ne pri kazdem navratu do pristavu).
    private static final String UVOD = "Jsi strážcův pomocník na malém ostrově, jehož loď právě dorazila ke břehu "
            + "v přístavu, bouře už začíná ustávat. Všimneš si ale, že maják nesvítí. Musíš ihned obnovit "
            + "jeho světlo ve věži, než se stane neštěstí.";
    // Nejvetsi delka radku pri vypisu do terminalu, delsi text se zalomi.
    private static final int SIRKA_RADKU = 80;

    private final HashMap<TypLokality, Lokalita> lokality;
    private final HerniPravidla pravidla = new HerniPravidla();
    private final UkladaniHry ukladani = new UkladaniHry();
    private final Path souborUlozeni;
    private final Path souborAutosave;
    private HerniStav stav;
    private final Scanner vstup;
    // Stav, ke kteremu se porovnavaji zmeny: posledni autosave, nebo stav po nove hre / nacteni.
    // Autosave se zapise, jen kdyz se od nej stav lisi.
    private String posledniAutosave;
    private boolean zemrelVTomtoTahu;

    public HerniSvet() throws IOException {
        this(Path.of("ulozena_hra.txt"), Path.of("autosave.txt"));
    }

    // Umoznuje testum pouzit vlastni soubory misto tech skutecnych.
    public HerniSvet(Path souborUlozeni, Path souborAutosave) throws IOException {
        this.souborUlozeni = souborUlozeni;
        this.souborAutosave = souborAutosave;
        lokality = new NacitatLokality().nacti("lokality.txt");
        nastavStav(HerniStav.novaHra());
        vstup = new Scanner(System.in);
    }

    public HerniStav getStav() { return stav; }

    // Kazdy novy stav (nova hra, nacteni, restart po smrti) se stava vychozim bodem pro autosave.
    private void nastavStav(HerniStav novy) {
        stav = novy;
        posledniAutosave = ukladani.prevedNaText(novy);
    }

    public void spust() {
        System.out.println("Vítej ve hře Maják!");
        System.out.println(MENU);
        boolean vMenu = true;

        while (true) {
            System.out.print("\n> ");

            // pro bezpecne ukonceni
            if (!vstup.hasNextLine()) break;

            String prikaz = vstup.nextLine().trim();
            String normalni = prikaz.toLowerCase();

            if (vMenu && !normalni.equals("nova") && !normalni.equals("nacti")
                    && !normalni.equals("nacti autosave") && !normalni.equals("konec")) {
                System.out.println(MENU);
                continue;
            }
            boolean konec = normalni.equals("konec");
            String vysledek = provedPrikaz(prikaz);
            if (!vysledek.isEmpty()) System.out.println(zalomText(vysledek, SIRKA_RADKU));
            if (konec || stav.jeKonecHry()) break;
            if (vMenu && (normalni.equals("nova") || vysledek.startsWith("Hra načtena"))) {
                vMenu = false;
            }
        }
    }

    // Rozdeli dlouhe radky mezi slovy tak, aby zadny nebyl delsi nez sirka (pokud tam neni extremne dlouhe slovo).
    // Kratke radky (napr. "   * jdi sklad") nechava beze zmeny.
    public static String zalomText(String text, int sirka) {
        StringBuilder vysledek = new StringBuilder();
        String[] radky = text.split("\n", -1);
        for (int i = 0; i < radky.length; i++) {
            if (i > 0) vysledek.append("\n");
            String radek = radky[i];
            if (radek.length() <= sirka) {
                vysledek.append(radek);
                continue;
            }
            int delkaRadku = 0;
            for (String slovo : radek.trim().split(" +")) {
                if (delkaRadku > 0 && delkaRadku + 1 + slovo.length() > sirka) {
                    vysledek.append("\n");
                    delkaRadku = 0;
                } else if (delkaRadku > 0) {
                    vysledek.append(" ");
                    delkaRadku++;
                }
                vysledek.append(slovo);
                delkaRadku += slovo.length();
            }
        }
        return vysledek.toString();
    }

    // Provede prikaz a pokud se tim zmenil stav hry, ulozi ho do autosave.
    public String provedPrikaz(String prikaz) {
        if (prikaz == null || prikaz.trim().isEmpty()) return "";

        // male pismena a jen jedna mezera mezi slovy (prikazy se pisou bez diakritiky)
        String text = prikaz.trim().toLowerCase().replaceAll("\\s+", " ");

        zemrelVTomtoTahu = false;
        String vysledek = vykonej(text);
        if (!BEZ_AUTOSAVE.contains(text)) {
            String chyba = autosave();
            if (chyba != null) vysledek += "\n" + chyba;
        }
        return vysledek;
    }

    private String autosave() {
        // Po smrti nechame v autosave stav pred osudnym tahem, hrac se k nemu muze vratit.
        // Skoncena hra (majak sviti nebo alternativni konec) uz se neuklada.
        if (zemrelVTomtoTahu || stav.jeKonecHry()) return null;
        String obsah = ukladani.prevedNaText(stav);
        if (obsah.equals(posledniAutosave)) return null;
        try {
            ukladani.uloz(stav, souborAutosave);
            posledniAutosave = obsah;
            return null;
        } catch (IOException e) {
            return "(Autosave selhal: " + e.getMessage() + ")";
        }
    }

    private String vykonej(String text) {
        // Prikaz rozdelime na prvni slovo a zbytek: "pouzij klic dvere" -> "pouzij" a "klic dvere".
        String[] slova = text.split(" ", 2);
        String nazevPrikazu = slova[0];
        String argument = "";
        if (slova.length > 1) argument = slova[1];

        if (BEZ_ARGUMENTU.contains(nazevPrikazu) && !argument.isEmpty()) {
            return "Příkaz '" + nazevPrikazu + "' se píše bez dalších slov.";
        }

        switch (nazevPrikazu) {
            case "nova": return novaHra();
            case "uloz": return uloz();
            case "konec": return "Konec hry.";
            case "prohledni": return prohledni();
            case "inventar": return inventar();
            case "ukoly": return pravidla.ukoly(stav);
            case "prikazy": return prikazy();
            case "napoveda": return napoveda();
            case "nacti":
                if (argument.isEmpty()) return nacti(souborUlozeni, "Hra načtena.");
                if (argument.equals("autosave")) return nacti(souborAutosave, "Hra načtena z autosave.");
                return "Napiš 'nacti' nebo 'nacti autosave'.";
            case "jdi":
                if (argument.isEmpty()) return "Napiš např. 'jdi sklad'.";
                return jdi(argument);
            case "vezmi":
                if (argument.isEmpty()) return "Napiš např. 'vezmi denik'.";
                return vezmi(argument);
            case "poloz":
                if (argument.isEmpty()) return "Napiš např. 'poloz denik'.";
                return poloz(argument);
            case "pouzij":
                if (argument.isEmpty()) return "Napiš např. 'pouzij klic dvere'.";
                return pouzij(argument);
            case "mluv":
                if (argument.isEmpty()) return "Napiš např. 'mluv strazce'.";
                if (argument.equals("strazce")) return pravidla.mluv(stav);
                return "Taková postava tu není.";
            case "aktivuj":
                if (argument.equals("svetlo")) return pravidla.aktivujSvetlo(stav);
                return "Napiš 'aktivuj svetlo'.";
            default:
                return "Neznámý příkaz. Zadej 'prikazy' nebo 'napoveda'.";
        }
    }

    public String jdi(String kam) {
        Lokalita aktualni = lokality.get(stav.getHrac().getPozice());
        Lokalita cil = najdiLokalitu(kam);
        if (cil == null) return "Takové místo neznám.";
        if (cil == aktualni) return "Tady už jsi.";
        if (!aktualni.sousediS(cil.getTyp())) return "Odsud se tam přímo nedostaneš.";

        String prekazka = pravidla.prekazkaNaCeste(stav, aktualni.getTyp(), cil.getTyp());
        if (prekazka != null) return prekazka;

        stav.getHrac().setPozice(cil.getTyp());
        return prohledni();
    }

    // Lokalitu lze zadat slovem z lokality.txt ("majak") i jejim ID ("vez").
    private Lokalita najdiLokalitu(String nazev) {
        return lokality.values().stream()
                .filter(l -> l.getPrikaz().equals(nazev) || l.getTyp().name().equalsIgnoreCase(nazev))
                .findFirst()
                .orElse(null);
    }

    public String prohledni() {
        TypLokality pozice = stav.getHrac().getPozice();
        Lokalita lokalita = lokality.get(pozice);
        String vysledek = "\n=== " + lokalita.getNazev() + " ===\n" + lokalita.getPopis(stav.isProudZapnuty());

        String predmetyTu = stav.getPredmety().stream()
                .filter(p -> p.jeVMistnosti(pozice))
                .map(Predmet::getNazev)
                .collect(Collectors.joining(", "));
        if (!predmetyTu.isEmpty()) vysledek += "\nLeží tu: " + predmetyTu;
        if (!lokalita.getObjekty().isEmpty()) vysledek += "\nJe zde: " + String.join(", ", lokalita.getObjekty());

        ArrayList<String> vychody = new ArrayList<>();
        for (TypLokality soused : lokalita.getSousedi()) {
            String vychod = lokality.get(soused).getPrikaz();
            if (pravidla.prekazkaNaCeste(stav, pozice, soused) != null) vychod += " (zatím nelze projít)";
            vychody.add(vychod);
        }
        vysledek += "\nVýchody: " + String.join(", ", vychody);
        return vysledek;
    }

    private String vezmi(String jmeno) {
        Predmet predmet = stav.najdiPredmet(jmeno);
        if (predmet == null || !predmet.jeVMistnosti(stav.getHrac().getPozice())) {
            return "Tento předmět tu není.";
        }
        if (predmet instanceof NebezpecnyPredmet nebezpecny && nebezpecny.getAktivace().equals("vezmi")) {
            stav.setMrtvy(true);
            return restartPoSmrti(nebezpecny.getZprava());
        }
        if (!stav.getHrac().vezmi(predmet)) return "Předmět nelze sebrat.";
        return "Sebral jsi: " + predmet.getNazev() + ".";
    }

    private String poloz(String jmeno) {
        Predmet predmet = stav.najdiPredmet(jmeno);
        if (predmet == null || !stav.getHrac().poloz(predmet.getId())) return "Tento předmět nemáš.";
        return "Položil jsi: " + predmet.getNazev() + ".";
    }

    private String inventar() {
        if (stav.getHrac().getInventar().isEmpty()) return "Inventář je prázdný.";
        String vysledek = "Inventář:";
        for (Predmet predmet : stav.getHrac().getInventar()) {
            vysledek += "\n " + predmet.getNazev() + " - " + predmet.getPopis();
        }
        return vysledek;
    }

    private String pouzij(String zadani) {
        String zprava = pravidla.pouzij(stav, zadani);
        if (stav.isMrtvy()) return restartPoSmrti(zprava);
        return zprava;
    }

    private String restartPoSmrti(String zprava) {
        zemrelVTomtoTahu = true;
        try {
            nastavStav(HerniStav.novaHra());
            return zprava + "\nZemřel jsi. Začínáš znovu v přístavu.";
        } catch (IOException e) {
            return zprava + "\nNepodařilo se obnovit svět: " + e.getMessage();
        }
    }

    private String novaHra() {
        try {
            nastavStav(HerniStav.novaHra());
            return "Nová hra.\n\n" + UVOD + "\n" + prohledni();
        } catch (IOException e) {
            return "Nová hra se nepodařila: " + e.getMessage();
        }
    }

    private String uloz() {
        try {
            ukladani.uloz(stav, souborUlozeni);
            return "Hra uložena.";
        } catch (IOException e) {
            return "Hru nelze uložit: " + e.getMessage();
        }
    }

    private String nacti(Path soubor, String zprava) {
        try {
            HerniStav nacteny = ukladani.nacti(soubor);
            nastavStav(nacteny);
            return zprava + "\n" + prohledni();
        } catch (IOException e) {
            return "Hru nelze načíst: " + e.getMessage();
        }
    }

    // Vsechny prikazy hry rozdelene do skupin.
    private String prikazy() {
        String vysledek = "Pohyb:";
        for (TypLokality typ : TypLokality.values()) {
            vysledek += "\n   * jdi " + lokality.get(typ).getPrikaz();
        }
        vysledek += ODDELOVAC + "Interakce:"
                + "\n   * prohledni"
                + "\n   * vezmi <předmět>"
                + "\n   * poloz <předmět>"
                + "\n   * pouzij <předmět> <cíl>"
                + "\n   * mluv <postava>"
                + "\n   * aktivuj svetlo";
        vysledek += ODDELOVAC + "Informace:"
                + "\n   * inventar"
                + "\n   * ukoly"
                + "\n   * napoveda (co se dá dělat tady)"
                + "\n   * prikazy";
        vysledek += ODDELOVAC + "Hra:"
                + "\n   * uloz"
                + "\n   * nacti"
                + "\n   * nacti autosave"
                + "\n   * nova"
                + "\n   * konec"
                + "\nHra se po každém tahu automaticky ukládá do autosave.";
        return vysledek;
    }

    // Co konkretne muze hrac udelat v aktualni lokalite.
    private String napoveda() {
        TypLokality pozice = stav.getHrac().getPozice();
        Lokalita lokalita = lokality.get(pozice);

        String vysledek = "Pohyb:";
        for (TypLokality soused : lokalita.getSousedi()) {
            if (pravidla.prekazkaNaCeste(stav, pozice, soused) == null) {
                vysledek += "\n   * jdi " + lokality.get(soused).getPrikaz();
            }
        }

        vysledek += ODDELOVAC + "Interakce:\n   * prohledni";
        for (Predmet predmet : stav.getPredmety()) {
            if (predmet.jeVMistnosti(pozice)) vysledek += "\n   * vezmi " + predmet.getId();
        }
        for (Predmet predmet : stav.getHrac().getInventar()) {
            vysledek += "\n   * poloz " + predmet.getId();
        }
        for (Predmet predmet : stav.getHrac().getInventar()) {
            vysledek += "\n   * pouzij " + predmet.getId();
        }

        if (lokalita.maObjekt("strážce") || lokalita.maObjekt("ovladač světla")) {
            vysledek += ODDELOVAC + "Postavy a objekty:";
            if (lokalita.maObjekt("strážce")) vysledek += "\n   * mluv strazce";
            if (lokalita.maObjekt("ovladač světla")) vysledek += "\n   * aktivuj svetlo";
        }

        vysledek += ODDELOVAC + "Informace:\n   * inventar\n   * ukoly\n   * prikazy";
        return vysledek;
    }
}
