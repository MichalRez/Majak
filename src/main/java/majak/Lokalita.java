package majak;

public class Lokalita {
    private final TypLokality typ;
    private final String nazev;
    private final String popis;
    private final TypLokality sever;
    private final TypLokality jih;
    private final TypLokality vychod;
    private final TypLokality zapad;

    public Lokalita(
            TypLokality typ, String nazev, String popis,
            TypLokality sever, TypLokality jih,
            TypLokality vychod, TypLokality zapad)
    {
        this.typ = typ;
        this.nazev = nazev;
        this.popis = popis;
        this.sever = sever;
        this.jih = jih;
        this.vychod = vychod;
        this.zapad = zapad;
    }

    public TypLokality getTyp() { return typ; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }

    public TypLokality getVychod(String smer) {
        if (smer.equals("sever")) return sever;
        if (smer.equals("jih")) return jih;
        if (smer.equals("vychod")) return vychod;
        if (smer.equals("zapad")) return zapad;
        return null;
    }

    public String vypisVychody() {
        String vysledek = "Vychody:";
        if (sever != null) vysledek += " sever";
        if (jih != null) vysledek += " jih";
        if (vychod != null) vysledek += " vychod";
        if (zapad != null) vysledek += " zapad";
        return vysledek;
    }

    public void vypisInformace() {
        System.out.println("\n=== " + nazev + " ===");
        System.out.println(popis);
        System.out.println(vypisVychody());
    }
}
