package majak;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class NacitatLokality {

    public HashMap<TypLokality, Lokalita> nacti(String nazevSouboru) throws IOException {
        HashMap<TypLokality, Lokalita> lokality = new HashMap<>();
        HashSet<String> pouzitePrikazy = new HashSet<>();
        InputStream soubor = getClass().getClassLoader().getResourceAsStream(nazevSouboru);
        if (soubor == null) {
            throw new IOException("Chybí soubor s lokalitami: " + nazevSouboru);
        }

        try (Scanner ctecka = new Scanner(soubor, StandardCharsets.UTF_8)) {
            int cisloRadku = 0;
            while (ctecka.hasNextLine()) {
                cisloRadku++;
                String radek = ctecka.nextLine().trim();
                if (radek.isEmpty() || radek.startsWith("#")) continue;
                String[] casti = radek.split(";", -1);
                if (casti.length != 7) {
                    throw new IOException("Chybný řádek v lokalitách: " + cisloRadku);
                }
                for (int i = 0; i < casti.length; i++) casti[i] = casti[i].trim();
                try {
                    TypLokality typ = TypLokality.valueOf(casti[0]);
                    String prikaz = casti[1];
                    if (lokality.containsKey(typ)) {
                        throw new IOException("Duplicitní lokalita: " + typ);
                    }
                    if (prikaz.isEmpty() || !pouzitePrikazy.add(prikaz)) {
                        throw new IOException("Prázdný nebo duplicitní příkaz na řádku " + cisloRadku);
                    }
                    ArrayList<TypLokality> sousedi = new ArrayList<>();
                    for (String soused : rozdel(casti[4])) {
                        sousedi.add(TypLokality.valueOf(soused));
                    }
                    lokality.put(typ, new Lokalita(typ, prikaz, casti[2], casti[3], casti[6],
                            sousedi, rozdel(casti[5])));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Neplatný typ lokality na řádku " + cisloRadku, e);
                }
            }
        }
        if (lokality.size() != TypLokality.values().length) {
            throw new IOException("Soubor musí obsahovat všech šest lokalit.");
        }
        zkontrolujCesty(lokality);
        return lokality;
    }

    // Vsechny cesty jsou obousmerne: kdyz vede cesta z A do B, musi vest i z B do A.
    private void zkontrolujCesty(HashMap<TypLokality, Lokalita> lokality) throws IOException {
        for (Lokalita lokalita : lokality.values()) {
            for (TypLokality soused : lokalita.getSousedi()) {
                if (!lokality.get(soused).sousediS(lokalita.getTyp())) {
                    throw new IOException("Cesta " + lokalita.getTyp() + " - " + soused + " není obousměrná.");
                }
            }
        }
    }

    // "DOMEK,SKLAD" -> [DOMEK, SKLAD]; prazdny text -> prazdny seznam
    private ArrayList<String> rozdel(String text) {
        ArrayList<String> vysledek = new ArrayList<>();
        for (String cast : text.split(",")) {
            if (!cast.trim().isEmpty()) vysledek.add(cast.trim());
        }
        return vysledek;
    }
}
