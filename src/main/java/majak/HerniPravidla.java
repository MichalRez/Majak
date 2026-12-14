package majak;

public class HerniPravidla {
    private final Strazce strazce = new Strazce();

    public String mluv(HerniStav stav) {
        return strazce.promluv(stav);
    }

    // Vrati duvod, proc mezi dvema sousednimi lokalitami nejde projit, nebo null, kdyz je cesta volna.
    public String prekazkaNaCeste(HerniStav stav, TypLokality odkud, TypLokality kam) {
        if (jeCestaMezi(odkud, kam, TypLokality.DILNA, TypLokality.STROJOVNA) && !stav.isDvereOdemcene()) {
            return "Dveře do strojovny jsou zamčené.";
        }
        if (jeCestaMezi(odkud, kam, TypLokality.STROJOVNA, TypLokality.VEZ) && !stav.isProudZapnuty()) {
            return "Do věže zatím nemůžeš, nefunguje proud.";
        }
        return null;
    }

    // Cesty jsou obousmerne, proto kontrolujeme oba smery.
    private boolean jeCestaMezi(TypLokality odkud, TypLokality kam, TypLokality a, TypLokality b) {
        return (odkud == a && kam == b) || (odkud == b && kam == a);
    }

    public String pouzij(HerniStav stav, String zadani) {
        if (zadani.equals("denik strazce")) return strazce.prijmiDenik(stav);

        if (zadani.equals("klic dvere")) {
            if (stav.getHrac().getPozice() != TypLokality.DILNA) return "Dveře zde nejsou.";
            if (stav.isDvereOdemcene()) return "Dveře už jsou odemčené.";
            if (!stav.getHrac().maPredmet("klic")) return "Tento předmět nemáš.";
            stav.setDvereOdemcene(true);
            return "Odemkl jsi dveře do strojovny.";
        }

        if (zadani.equals("pojistka rozvadec")) {
            if (stav.getHrac().getPozice() != TypLokality.STROJOVNA) return "Rozvaděč zde není.";
            if (stav.isProudZapnuty()) return "Proud už funguje.";
            if (!stav.getHrac().maPredmet("pojistka")) return "Tento předmět nemáš.";
            stav.getHrac().odeber("pojistka");
            stav.setProudZapnuty(true);
            return "Pojistka vložena. Napájení obnoveno. Cesta do věže je volná.";
        }

        // Nebezpecne predmety: zadani zacina ID predmetu a za nim muze byt cil, napr. "baterie rozvadec".
        for (Predmet predmet : stav.getPredmety()) {
            String id = predmet.getId();
            if (predmet instanceof NebezpecnyPredmet nebezpecny
                    && (zadani.equals(id) || zadani.startsWith(id + " "))) {
                String cil = zadani.substring(id.length()).trim();
                return pouzijNebezpecny(stav, nebezpecny, cil);
            }
        }

        if (zadani.equals("denik") || zadani.equals("klic") || zadani.equals("pojistka")) {
            return "Musíš zadat i cíl použití.";
        }
        return "Tento předmět nelze takto použít.";
    }

    private String pouzijNebezpecny(HerniStav stav, NebezpecnyPredmet predmet, String cil) {
        if (!stav.getHrac().maPredmet(predmet.getId())) return "Tento předmět nemáš.";
        if (!predmet.getAktivace().equals("pouzij")) return "Tento předmět nelze použít.";
        if (!predmet.getCil().equals(cil)) {
            if (cil.isEmpty()) return "Musíš zadat i cíl použití.";
            return "Tento předmět nelze takto použít.";
        }
        if (!predmet.muzeSeSpustit(stav)) return predmet.getZpravaNeskodna();

        // Svetlice je alternativni konec: hrac zemre, ale lod zachrani, takze hra konci (zadny restart).
        if (predmet.getId().equals("svetlice")) {
            stav.setAlternativniKonec(true);
            return predmet.getZprava() + "\nZemřel jsi, ale loď je zachráněna. ALTERNATIVNÍ KONEC.";
        }
        stav.setMrtvy(true);
        return predmet.getZprava();
    }

    public String aktivujSvetlo(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.VEZ) {
            return "Ovladač světla není tady.";
        }
        if (!stav.isProudZapnuty()) return "Nejprve musíš obnovit proud.";
        if (stav.isSvetloZapnute()) return "Maják už svítí.";
        stav.setSvetloZapnute(true);
        return "Maják se rozsvítil. Loď bezpečně proplouvá. Vyhrál jsi!";
    }

    public String ukoly(HerniStav stav) {
        String vysledek = "Hlavní úkol: Rozsviť maják. ";
        if (!stav.getUkolStrazce().getStav().equals("SPLNENY")) {
            vysledek += "Další krok: získej klíč od strážce.";
        } else if (!stav.isDvereOdemcene()) {
            vysledek += "Další krok: odemkni dveře v dílně.";
        } else if (!stav.isProudZapnuty()) {
            vysledek += "Další krok: vlož pojistku do rozvaděče.";
        } else if (!stav.isSvetloZapnute()) {
            vysledek += "Další krok: aktivuj světlo ve věži.";
        } else {
            vysledek += "SPLNĚNO.";
        }
        if (!stav.getUkolStrazce().getStav().equals("NEZNAMY")) {
            vysledek += "\nÚkol strážce (" + stav.getUkolStrazce().getNazev() + "): " + stav.getUkolStrazce().getPopisStavu();
        }
        return vysledek;
    }
}
