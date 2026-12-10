package majak;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class HerniSvet {
    private final ArrayList<Lokalita> lokality;
    private final HerniPravidla pravidla = new HerniPravidla();
    private final UkladaniHry ukladani = new UkladaniHry();
    private final Path souborUlozeni = Path.of("ulozena_hra.txt");
    private HerniStav stav;
    private final Scanner vstup;

    public HerniSvet() throws IOException {
        lokality = new NacitatLokality().nacti("lokality.txt");
        stav = HerniStav.novaHra();
        vstup = new Scanner(System.in);
    }

    public HerniStav getStav() {return stav;}

    public void spust() {
        System.out.println("Vitej ve hre Majak!");
        System.out.println("Zadej 'nova', 'nacti', nebo 'konec'.");
        boolean vMenu = true;

        while (true) {
            System.out.print("\n> ");

            // pro bezpecne ukonceni
            if (!vstup.hasNextLine()) break;

            String prikaz = vstup.nextLine().trim();
            String normalni = prikaz.toLowerCase();

            if (vMenu && !normalni.equals("nova") && !normalni.equals("nacti") && !normalni.equals("konec")) {
                System.out.println("Zadej 'nova', 'nacti', nebo 'konec'.");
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

        // pro testy?
    public String provedPrikaz(String prikaz)
    {
    if (prikaz == null || prikaz.trim().isEmpty()) return "";

    // oprava pripadnych typos
    String text = prikaz.trim().toLowerCase().replaceAll("\\s+", " ");

    if (text.equals("konec")) return "konec hry.";
    if (text.equals("nacti")) return nacti();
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
        try {
            stav = HerniStav.novaHra();
            return zprava + "\nZemrel jsi. Zacinas znovu v pristavu.";
        } catch(IOException e) {
            return zprava + "\nNepodarilo se obnovit svet: " + e.getMessage();
        }
    }

    private String novaHra() {
        try {
            stav = HerniStav.novaHra();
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

    private String nacti() {
        try {
            HerniStav nacteny = ukladani.nacti(souborUlozeni);
            stav = nacteny;
            return "Hra nactena.\n" + prohledni();
        } catch(IOException e) {
            return "Hru nelze nacist: " + e.getMessage();
        }
    }

    private String napoveda() {
        return "Prikazy: 'nova', 'jdi sever'(jih/vychod/zapad), 'prohledni' \n 'vezmi predmet', 'poloz predmet', "
                + "'inventar', 'mluv strazce' \n 'pouzij predmet cil', 'aktivuj svetlo', 'ukoly', 'uloz' \n 'nacti', 'napoveda', 'konec'";
    }


    private Lokalita najdiLokalitu(TypLokality typ) {
        for (Lokalita lokalita : lokality) {
            if (lokalita.getTyp() == typ) return lokalita;
        }
        throw new IllegalStateException("Chybi lokalita: " + typ);
    }
}