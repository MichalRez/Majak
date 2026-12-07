import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class HerniSvet {
    private ArrayList<Lokalita> lokality;
    private Lokalita aktualniLokalita;
    private Scanner vstup;

    public HerniSvet() throws FileNotFoundException {
        NacitatLokality nacitac = new NacitatLokality();
        lokality = nacitac.nacti("src/lokality.txt");
        aktualniLokalita = najdiLokalitu(TypLokality.PRISTAV);
        vstup = new Scanner(System.in);
    }

    public void spust() {
        System.out.println("Vitej ve hre Majak!");
        System.out.println("Prikazy: jdi sever/jih/vychod/zapad, prohledni, konec");
        aktualniLokalita.vypisInformace();

        boolean hrajeSe = true;
        while (hrajeSe) {
            System.out.print("Prikazy: jdi (smer), prohledni, konec\n\n> ");
            String prikaz = vstup.nextLine().trim().toLowerCase();

            if (prikaz.equals("konec")) {
                System.out.println("Konec hry.");
                hrajeSe = false;
            } else if (prikaz.equals("prohledni")) {
                aktualniLokalita.vypisInformace();
            } else if (prikaz.startsWith("jdi ")) {
                String smer = prikaz.substring(4).trim();
                jdi(smer);
            } else if (prikaz.equals("jdi")) {
                System.out.println("Napis napr. jdi sever.");
            } else {
                System.out.println("Neznamy prikaz.");
            }
        }
    }

    private void jdi(String smer) {
        TypLokality kam = aktualniLokalita.getVychod(smer);

        if (kam == null) {
            System.out.println("Timto smerem cesta nevede.");
            return;
        }

        // Zatim nemame klic ani pojistku, proto jsou tyto cesty zavrene.
        if (aktualniLokalita.getTyp() == TypLokality.DILNA
                && kam == TypLokality.STROJOVNA) {
            System.out.println("Dvere do strojovny jsou zamcene.");
            return;
        }
        if (aktualniLokalita.getTyp() == TypLokality.STROJOVNA
                && kam == TypLokality.VEZ) {
            System.out.println("Do veze zatim nemuzes. Nefunguje proud.");
            return;
        }

        aktualniLokalita = najdiLokalitu(kam);
        aktualniLokalita.vypisInformace();
    }

    private Lokalita najdiLokalitu(TypLokality typ) {
        for (Lokalita lokalita : lokality) {
            if (lokalita.getTyp() == typ) {
                return lokalita;
            }
        }
        return null;
    }
}
