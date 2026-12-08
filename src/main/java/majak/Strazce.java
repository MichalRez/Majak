package majak;

public class Strazce {
    private final String jmeno = "strazce";

    public String getJmeno() { return jmeno; }

    public String promluv(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.DOMEK) {
            return "Strazce zde neni.";
        }
        Ukol ukol = stav.getUkolStrazce();
        if (ukol.getStav().equals("SPLNENY")) {
            return "Strazce: Dekuji za denik. Klic otevira dvere v dilne.";
        }
        if (ukol.getStav().equals("NEZNAMY")) {
            ukol.aktivuj();
            return "Strazce: Ztratil jsem denik. Zkus sklad. Vrat mi ho a dam ti klic.";
        }
        if (stav.getHrac().maPredmet("denik")) {
            return "Strazce: Mas muj denik! Napis pouzij denik strazce.";
        }
        return "Strazce: Denik porad lezi nekde ve skladu.";
    }

    public String prijmiDenik(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.DOMEK) {
            return "Strazce zde neni.";
        }
        if (stav.getUkolStrazce().getStav().equals("SPLNENY")) {
            return "Denik jsi uz predal.";
        }
        if (!stav.getHrac().maPredmet("denik")) {
            return "Tento predmet nemas.";
        }
        Predmet klic = stav.najdiPredmet("klic");
        if (klic == null || !klic.getUmisteni().equals("NEZISKANY")) {
            return "Klic neni dostupny.";
        }
        stav.getHrac().odeber("denik");
        stav.getHrac().pridejPredmet(klic);
        stav.getUkolStrazce().spln();
        return "Vratil jsi denik. Ziskal jsi klic. Ukol strazce splnen.";
    }
}


