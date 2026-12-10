package majak;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Set;

public class HerniSvet {
    private static final String MENU = "Zadej 'nova', 'nacti', 'nacti autosave' nebo 'konec'.";
    // Prikazy, po kterych se autosave nedela: jen nacitaji/zakladaji hru, nebo ji ukoncuji.
    private static final Set<String> BEZ_AUTOSAVE = Set.of("nova", "nacti", "nacti autosave", "uloz", "konec");

    private final ArrayList<Lokalita> lokality;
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

    public HerniStav getStav() {return stav;}

    // Kazdy novy stav (nova hra, nacteni, restart po smrti) se stava vychozim bodem pro autosave.
    private void nastavStav(HerniStav novy) {
        stav = novy;
        posledniAutosave = ukladani.prevedNaText(novy);
    }

    public void spust() {
        System.out.println("Vitej ve hre Majak!");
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
            boolean vyhraPred = stav.isSvetloZapnute();
            String vysledek = provedPrikaz(prikaz);
            if (!vysledek.isEmpty()) System.out.println(vysledek);
            if (konec || stav.isSvetloZapnute() || vyhraPred) break;
            if (vMenu && (normalni.equals("nova") || vysledek.startsWith("Hra nactena"))) {
                vMenu = false;
            }
        }
    }

    // Provede prikaz a pokud se tim zmenil stav hry, ulozi ho do autosave.
    public String provedPrikaz(String prikaz)
    {
    if (prikaz == null || prikaz.trim().isEmpty()) return "";

    // oprava pripadnych typos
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
        // Rozsviceny majak znamena konec hry, ten uz se neuklada.
        if (zemrelVTomtoTahu || stav.isSvetloZapnute()) return null;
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
    if (text.equals("konec")) return "konec hry.";
    if (text.equals("nacti autosave")) return nacti(souborAutosave, "Hra nactena z autosave.");
    if (text.equals("nacti")) return nacti(souborUlozeni, "Hra nactena.");
    if (text.equals("nova")) return novaHra();
    if (text.equals("uloz")) return uloz();
    if (text.equals("prohledni")) return prohledni();
    if (text.equals("inventar")) return Inventar();
    if (text.equals("ukoly")) return pravidla.ukoly(stav);
    if (text.equals("napoveda")) return napoveda();
    if (text.equals("mluv strazce")) return pravidla.mluv(stav);
    if (text.equals("mluv")) return "Napis napr. mluv strazce.";
    if (text.equals("aktivuj svetlo")) return pravidla.aktivujSvetlo(stav);
    if (text.startsWith("jdi ")) return jdi(text.substring(4));
    if (text.equals("jdi")) return "Napis napr. 'jdi sever'.";
    if (text.startsWith("vezmi ")) return vezmi(text.substring(6));
    if (text.equals("vezmi")) return "Napis napr. vezmi denik.";
    if (text.startsWith("poloz ")) return poloz(text.substring(6));
    if (text.equals("poloz")) return "Napis napr. poloz denik.";
    if (text.startsWith("pouzij ")) return pouzij(text.substring(7));
    if (text.equals("pouzij")) return "Napis napr. pouzij klic dvere.";
    return "Neznamy prikaz. Zadej 'napoveda'.";
    }

    public String jdi(String smer) {
        Lokalita aktualni = najdiLokalitu(stav.getHrac().getPozice());
        TypLokality kam = aktualni.getVychod(smer);
        if (kam == null) return "Timto smerem cesta nevede.";

        TypLokality odkud = aktualni.getTyp();
        // Kontrola validity dveri strojovny
        if (((odkud == TypLokality.DILNA && kam == TypLokality.STROJOVNA)
                || (odkud == TypLokality.STROJOVNA && kam == TypLokality.DILNA))
                && !stav.isDvereOdemcene()) {
            return "Dvere do strojovny jsou zamcene.";
        }

        // kontrola proudu
        if (((odkud == TypLokality.STROJOVNA && kam == TypLokality.VEZ)
                || (odkud == TypLokality.VEZ && kam == TypLokality.STROJOVNA))
                && !stav.isProudZapnuty()) {
            return "Do veze zatim nemuzes, nefunguje proud.";
        }
        stav.getHrac().setPozice(kam);
        return prohledni();
    }

    public String prohledni() {
        Lokalita lokalita = najdiLokalitu(stav.getHrac().getPozice());
        String vysledek = "\n== " + lokalita.getNazev() + " ===\n" + lokalita.getPopis();
        for (Predmet predmet : stav.getPredmety()) {
            if (predmet.getUmisteni().equals(stav.getHrac().getPozice().name())) {
                vysledek += "\nLezi tu " + predmet.getNazev();
            }
        }
        if (stav.getHrac().getPozice() == TypLokality.DOMEK) vysledek += "\nJe zde strazce.";
        if (stav.getHrac().getPozice() == TypLokality.STROJOVNA) vysledek += "\nJe zde rozvadec.";
        if (stav.getHrac().getPozice() == TypLokality.VEZ) vysledek += "\nJe zde ovladac svetla.";
        vysledek += "\n" + lokalita.vypisVychody();
        if (stav.getHrac().getPozice() == TypLokality.DILNA && !stav.isDvereOdemcene()) {
            vysledek += " (vychod: zamcene dvere)";
        }
        if (stav.getHrac().getPozice() == TypLokality.STROJOVNA && !stav.isProudZapnuty()) {
            vysledek += " (sever: bez proudu)";
        }
        return vysledek;
    }

    private String vezmi(String id) {
    Predmet predmet = stav.najdiPredmet(id);
    if (predmet == null || !predmet.getUmisteni().equals(stav.getHrac().getPozice().name())) {
        return "Tento predmet tu neni.";
    }
    if (predmet instanceof NebezpecnyPredmet nebezpecny) {
        if (nebezpecny.getAktivace().equals("vezmi")) {
            stav.setMrtvy(true);
            return restartPoSmrti(nebezpecny.getZprava());
        }
    }
    if (!stav.getHrac().vezmi(predmet)) return "Predmet nelze sebrat.";
    return "Sebral jsi: " + predmet.getNazev() + ".";
    }

    private String poloz(String id) {
        if (!stav.getHrac().poloz(id)) return "Tento predmet nemas.";
        return "Poloil jsi: " + id + ".";
    }

    private String Inventar() {
    if (stav.getHrac().getInventar().isEmpty()) return "Inventar je prazdny.";
    String vysledek = "Inventar: ";
    for (Predmet predmet : stav.getHrac().getInventar()) {
        vysledek += "\n " + predmet.getNazev();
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
            return zprava + "\nZemrel jsi. Zacinas znovu v pristavu.";
        } catch(IOException e) {
            return zprava + "\nNepodarilo se obnovit svet: " + e.getMessage();
        }
    }

    private String novaHra() {
        try {
            nastavStav(HerniStav.novaHra());
            return "Nova hra.\n" + prohledni();
        } catch(IOException e) {
            return "Nova hra se nepodarila: " + e.getMessage();
        }
    }

    private String uloz() {
        try {
            ukladani.uloz(stav, souborUlozeni);
            return "Hra ulozena.";
        } catch(IOException e) {
            return "Hru nelze ulozit: " + e.getMessage();
        }
    }

    private String nacti(Path soubor, String zprava) {
        try {
            HerniStav nacteny = ukladani.nacti(soubor);
            nastavStav(nacteny);
            return zprava + "\n" + prohledni();
        } catch(IOException e) {
            return "Hru nelze nacist: " + e.getMessage();
        }
    }

    private String napoveda() {
        return "Prikazy: 'nova', 'jdi sever'(jih/vychod/zapad), 'prohledni' \n 'vezmi predmet', 'poloz predmet', "
                + "'inventar', 'mluv strazce' \n 'pouzij predmet cil', 'aktivuj svetlo', 'ukoly', 'uloz' \n 'nacti', 'nacti autosave', 'napoveda', 'konec'"
                + "\n Hra se po kazdem tahu automaticky uklada do autosave.";
    }


    private Lokalita najdiLokalitu(TypLokality typ) {
        for (Lokalita lokalita : lokality) {
            if (lokalita.getTyp() == typ) return lokalita;
        }
        throw new IllegalStateException("Chybi lokalita: " + typ);
    }
}