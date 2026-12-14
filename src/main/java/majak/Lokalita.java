package majak;

import java.util.ArrayList;

public class Lokalita {
    private final TypLokality typ;
    private final String prikaz;
    private final String nazev;
    private final String popis;
    private final String popisSProudem;
    private final ArrayList<TypLokality> sousedi;
    private final ArrayList<String> objekty;

    public Lokalita(TypLokality typ, String prikaz, String nazev, String popis, String popisSProudem,
                    ArrayList<TypLokality> sousedi, ArrayList<String> objekty) {
        this.typ = typ;
        this.prikaz = prikaz;
        this.nazev = nazev;
        this.popis = popis;
        this.popisSProudem = popisSProudem;
        this.sousedi = sousedi;
        this.objekty = objekty;
    }

    public TypLokality getTyp() { return typ; }
    public String getPrikaz() { return prikaz; }
    public String getNazev() { return nazev; }

    // Nektere lokality (strojovna) vypadaji po obnoveni proudu jinak.
    public String getPopis(boolean proudZapnuty) {
        if (proudZapnuty && !popisSProudem.isEmpty()) return popisSProudem;
        return popis;
    }
    public ArrayList<TypLokality> getSousedi() { return new ArrayList<>(sousedi); }
    public ArrayList<String> getObjekty() { return new ArrayList<>(objekty); }

    public boolean sousediS(TypLokality jina) {
        return sousedi.contains(jina);
    }

    public boolean maObjekt(String objekt) {
        return objekty.contains(objekt);
    }
}
