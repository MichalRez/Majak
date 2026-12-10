package majak;

public class HerniPravidla {
    private final Strazce strazce = new Strazce();

    public String mluv(HerniStav stav) {
        return strazce.promluv(stav);
    }

    public String pouzij(HerniStav stav, String zadani) {
        if (zadani.equals("denik strazce")) return strazce.prijmiDenik(stav);

        if (zadani.equals("klic dvere")) {
            if (stav.getHrac().getPozice() != TypLokality.DILNA) return "Dvere zde nejsou.";
            if (stav.isDvereOdemcene()) return "Dvere uz jsou odemcene.";
            if (!stav.getHrac().maPredmet("klic")) return "Tento predmet nemas.";
            stav.setDvereOdemcene(true);
            return "Odemkl jsi dvere do strojovny.";
        }

        if (zadani.equals("pojistka rozvadec")) {
            if (stav.getHrac().getPozice() != TypLokality.STROJOVNA) return "Rozvadec zde neni.";
            if (stav.isProudZapnuty()) return "Proud uz funguje.";
            if (!stav.getHrac().maPredmet("pojistka")) return "Tento predmet nemas.";
            stav.getHrac().odeber("pojistka");
            stav.setProudZapnuty(true);
            return "Pojistka vlozena. Napajeni obnoveno. Cesta do veze je volna.";
        }

        if (zadani.equals("lahev rumu")) {
            if (!stav.getHrac().maPredmet("lahev rumu")) return "Tento predmet nemas.";
            NebezpecnyPredmet rum = (NebezpecnyPredmet) stav.najdiPredmet("lahev rumu");
            stav.setMrtvy(true);
            return rum.getZprava();
        }

        if (zadani.equals("svetlice")) {
            if (stav.getHrac().getPozice() != TypLokality.VEZ) return "Svetlici muzes zapalit jen na vezi.";
            if (!stav.getHrac().maPredmet("svetlice")) return "Tento predmet nemas.";
            NebezpecnyPredmet svetlice = (NebezpecnyPredmet) stav.najdiPredmet("svetlice");
            stav.setAlternativniKonec(true);
            stav.setMrtvy(true);
            return svetlice.getZprava() + " (Alternativni konec.)";
        }

        if (zadani.equals("denik") || zadani.equals("klic") || zadani.equals("pojistka")) {
            return "Musis zadat i cil pouziti.";
        }
        return "Tento predmet nelze takto pouzit.";
    }

    public String aktivujSvetlo(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.VEZ) {
            return "Ovladac svetla neni tady.";
        }
        if (!stav.isProudZapnuty()) return "Nejprve musis obnovit proud.";
        if (stav.isSvetloZapnute()) return "Majak uz sviti.";
        stav.setSvetloZapnute(true);
        return "Majak se rozsvitil. Lod bezpecne proplouva. Vyhral jsi!";
    }

    public String ukoly(HerniStav stav) {
        String vysledek = "Hlavni ukol: Rozsvit majak. ";
        if (!stav.getUkolStrazce().getStav().equals("SPLNENY")) {
            vysledek += "Dalsi krok: ziskej klic od strazce.";
        } else if (!stav.isDvereOdemcene()) {
            vysledek += "Dalsi krok: odemkni dvere v dilne.";
        } else if (!stav.isProudZapnuty()) {
            vysledek += "Dalsi krok: vloz pojistku do rozvadece.";
        } else if (!stav.isSvetloZapnute()) {
            vysledek += "Dalsi krok: aktivuj svetlo ve vezi.";
        } else {
            vysledek += "SPLNENO.";
        }
        if (!stav.getUkolStrazce().getStav().equals("NEZNAMY")) {
            vysledek += "\nUkol strazce: " + stav.getUkolStrazce().getStav();
        }
        return vysledek;
    }
}