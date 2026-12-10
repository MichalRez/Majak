package majak;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class HerniSvet {
    private final ArrayList<Lokalita> lokality;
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
        System.out.println("Napis 'napoveda' pro vypis prikazu.");
        System.out.println(prohledni());

        while (true) {
            System.out.print("\n> ");

            // pro bezpecne ukonceni
            if (!vstup.hasNextLine()) break;

            String prikaz = vstup.nextLine();
            String vysledek = provedPrikaz(prikaz);
            if (!vysledek.isEmpty()) System.out.println(vysledek);
            if (prikaz.trim().equalsIgnoreCase("konec") || stav.isSvetloZapnute()) break;
        }
    }


        public String provedPrikaz(String prikaz)
        {
        if (prikaz == null || prikaz.trim().isEmpty()) return "";

        // oprava pripadnych typos
        String text = prikaz.trim().toLowerCase().replaceAll("\\s+", " ");

        if (text.equals("konec")) return "konec hry.";
        if (text.equals("prohledni")) return prohledni();
        if (text.startsWith("jdi ")) return jdi(text.substring(4));
        if (text.equals("jdi")) return "Napis napr. 'jdi sever'.";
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
            return "/n=== " + lokalita.getNazev() + " ===/n" + lokalita.getPopis() + "/n" + lokalita.vypisVychody();
        }

        private Lokalita najdiLokalitu(TypLokality typ) {
            for (Lokalita lokalita : lokality) {
                if (lokalita.getTyp() == typ) return lokalita;
            }
            throw new IllegalStateException("Chybi lokalita: " + typ);
        }
    }