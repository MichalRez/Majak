package majak;

public class Lokalita {
    private TypLokality typ;
    private String nazev;
    private String popis;
    private TypLokality sever;
    private TypLokality jih;
    private TypLokality vychod;
    private TypLokality zapad;

    public Lokalita(TypLokality typ, String nazev, String popis,
                   TypLokality sever, TypLokality jih,
                   TypLokality vychod, TypLokality zapad) {
        this.typ = typ;
        this.nazev = nazev;
        this.popis = popis;
        this.sever = sever;
        this.jih = jih;
        this.vychod = vychod;
        this.zapad = zapad;
    }

    public TypLokality getTyp() {
        return typ;
    }

    public TypLokality getVychod(String smer) {
        if (smer.equals("sever")) {
            return sever;
        } else if (smer.equals("jih")) {
            return jih;
        } else if (smer.equals("vychod")) {
            return vychod;
        } else if (smer.equals("zapad")) {
            return zapad;
        }
        return null;
    }

    public void vypisInformace() {
        System.out.println();
        System.out.println("=== " + nazev + " ===");
        System.out.println(popis);
        System.out.print("Vychody: ");

        if (sever != null) System.out.print("sever ");
        if (jih != null) System.out.print("jih ");
        if (vychod != null) System.out.print("vychod ");
        if (zapad != null) System.out.print("zapad ");
        System.out.println();
    }
}
