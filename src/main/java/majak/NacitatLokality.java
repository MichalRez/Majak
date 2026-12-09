package majak;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

public class NacitatLokality {

    public ArrayList<Lokalita> nacti(String nazevSouboru) throws IOException {
        ArrayList<Lokalita> lokality = new ArrayList<>();
        HashSet<TypLokality> pouziteTypy = new HashSet<>();
        InputStream soubor = getClass().getClassLoader().getResourceAsStream(nazevSouboru);
        if (soubor == null) {
            throw new IOException("Chybi soubor s lokalitami: " + nazevSouboru);
        }

        try (Scanner ctecka = new Scanner(soubor, "UTF-8")) {
            int cisloRadku = 0;
            while (ctecka.hasNextLine()) {
                cisloRadku++;
                String radek = ctecka.nextLine().trim();
                if (radek.isEmpty() || radek.startsWith("#")) continue;
                String[] casti = radek.split(";", -1);
                if (casti.length != 7) {
                    throw new IOException("Chybny radek v lokalitach: " + cisloRadku);
                }
                try {
                    TypLokality typ = TypLokality.valueOf(casti[0].trim());
                    if (!pouziteTypy.add(typ)) {
                        throw new IOException("Duplicitni lokalita: " + typ);
                    }
                    Lokalita lokalita = new Lokalita(typ, casti[1].trim(), casti[2].trim(),
                            prevedTyp(casti[3]), prevedTyp(casti[4]),
                            prevedTyp(casti[5]), prevedTyp(casti[6]));
                    lokality.add(lokalita);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Neplatny typ lokality na radku " + cisloRadku, e);
                }
            }
        }
        if (lokality.size() != TypLokality.values().length) {
            throw new IOException("Soubor musi obsahovat vsech sest lokalit.");
        }
        return lokality;
    }

    private TypLokality prevedTyp(String text) {
        text = text.trim();
        if (text.equals("-")) return null;
        return TypLokality.valueOf(text);
    }
}
