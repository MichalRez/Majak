package majak;

public class HerniPravidla {
    private final Strazce strazce = new Strazce();

    public String mluv(HerniStav stav) {
        return strazce.promluv(stav);
    }

    public String pouzij(HerniStav stav, String zadani) {
        if (zadani.equals("denik strazce")) {
            return strazce.prijmiDenik(stav);
        }
        return "Tento predmet nelze takto pouzit.";
    }

    public String aktivujSvetlo(HerniStav stav) {
        return "Nejprve musis opravit napajeni.";
    }

    public String ukoly(HerniStav stav) {
        return "Hlavni ukol: Rozsvit majak. Nejprve ziskej klic od strazce.";
    }
}
