package majak;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

public class NacitatPredmety {
    public ArrayList<Predmet> nacti(String nazevSouboru) throws IOException {
        ArrayList<Predmet> predmety = new ArrayList<>();
        HashSet<String> pouziteId = new HashSet<>();
        InputStream soubor = getClass().getClassLoader().getResourceAsStream(nazevSouboru);
        if (soubor == null) throw new IOException("Chybí soubor: " + nazevSouboru);

        try (Scanner ctecka = new Scanner(soubor, StandardCharsets.UTF_8)) {
            int cisloRadku = 0;
            while (ctecka.hasNextLine()) {
                cisloRadku++;
                String radek = ctecka.nextLine().trim();
                if (radek.isEmpty() || radek.startsWith("#")) continue;
                String[] casti = radek.split(";", -1);
                if (casti.length != 10) throw new IOException("Chybný předmět na řádku " + cisloRadku);
                for (int i = 0; i < casti.length; i++) casti[i] = casti[i].trim();
                String id = casti[0].trim().toLowerCase(java.util.Locale.ROOT);
                if (id.isEmpty() || !pouziteId.add(id)) {
                    throw new IOException("Duplicitní nebo prázdné ID na řádku " + cisloRadku);
                }
                try {
                    if (casti[4].equals("NEBEZPECNY")) {
                        if (casti[5].isEmpty() || casti[8].isEmpty()) {
                            throw new IllegalArgumentException("Chybí pravidla nástrahy.");
                        }
                        predmety.add(new NebezpecnyPredmet(id, casti[1], casti[2], casti[3],
                                casti[5], casti[6], casti[7], casti[8], casti[9]));
                    } else if (casti[4].equals("BEZNY")) {
                        predmety.add(new Predmet(id, casti[1], casti[2], casti[3]));
                    } else {
                        throw new IllegalArgumentException("Neznámý typ předmětu.");
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Neplatný předmět na řádku " + cisloRadku, e);
                }
            }
        }
        if (predmety.isEmpty()) {
            throw new IOException("Soubor neobsahuje žádné předměty.");
        }
        return predmety;
    }
}
