package majak;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;


public class NacitatPredmety {
    public ArrayList<Predmet> nacti(String nazevSouboru) throws IOException {
        ArrayList<Predmet> predmety = new ArrayList<>();
        HashSet<String> pouziteId = new HashSet<>();

        InputStream soubor = getClass().getClassLoader().getResourceAsStream(nazevSouboru);
        if (soubor == null) throw new IOException("Chybi soubor: " + nazevSouboru);

        try (Scanner ctecka = new Scanner(soubor, "UTF-8")) {
            int cisloRadku = 0;
            while (ctecka.hasNextLine()) {
                cisloRadku++;
                String radek = ctecka.nextLine().trim();
                if (radek.isEmpty() || radek.startsWith("#")) continue;
                String[] casti = radek.split(";", -1);
                if (casti.length != 7) throw new IOException("Chybny predmet na radku " + cisloRadku);
                String id = casti[0].trim().toLowerCase();
                if (id.isEmpty() || !pouziteId.add(id)) {
                    throw new IOException("Duplicitni nebo prazdne ID na radku " + cisloRadku);
                }
                try {
                    predmety.add(new Predmet(id, casti[1].trim(), casti[2].trim(), casti[3].trim()));
                }
                catch (IllegalArgumentException e) {
                    throw new IOException("Neplatny predmet na radku " + cisloRadku, e);
                }
            }
        }
        return predmety;
    }
}