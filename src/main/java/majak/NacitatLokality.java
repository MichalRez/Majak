package majak;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class NacitatLokality {

    public ArrayList<Lokalita> nacti(String nazevSouboru) throws FileNotFoundException {
        ArrayList<Lokalita> lokality = new ArrayList<>();
        Scanner soubor = new Scanner(new File(nazevSouboru), "UTF-8");

        while (soubor.hasNextLine()) {
            String radek = soubor.nextLine();
            if (radek.trim().isEmpty()) {
                continue;
            }

            String[] casti = radek.split(";", -1);

            TypLokality typ = TypLokality.valueOf(casti[0]);
            String nazev = casti[1];
            String popis = casti[2];
            TypLokality sever = prevedTyp(casti[3]);
            TypLokality jih = prevedTyp(casti[4]);
            TypLokality vychod = prevedTyp(casti[5]);
            TypLokality zapad = prevedTyp(casti[6]);

            Lokalita lokalita = new Lokalita(typ, nazev, popis,
                    sever, jih, vychod, zapad);
            lokality.add(lokalita);
        }

        soubor.close();
        return lokality;
    }

    private TypLokality prevedTyp(String text) {
        if (text.equals("-")) {
            return null;
        }
        return TypLokality.valueOf(text);
    }
}
