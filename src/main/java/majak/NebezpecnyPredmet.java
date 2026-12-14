package majak;

// Predmet, ktery hrace zabije. Spusti se bud sebranim ("vezmi"), nebo pouzitim ("pouzij").
public class NebezpecnyPredmet extends Predmet {
    private final String aktivace;
    private final String cil;
    private final String podminka;
    private final String zprava;
    private final String zpravaNeskodna;

    public NebezpecnyPredmet(String id, String nazev, String popis, String umisteni, String aktivace,
                             String cil, String podminka, String zprava, String zpravaNeskodna) {
        super(id, nazev, popis, umisteni);
        if (!aktivace.equals("vezmi") && !aktivace.equals("pouzij")) {
            throw new IllegalArgumentException("Neznámá aktivace: " + aktivace);
        }
        if (!podminka.isEmpty() && !podminka.equals("PROUD")) {
            TypLokality.valueOf(podminka);
        }
        this.aktivace = aktivace;
        this.cil = cil;
        this.podminka = podminka;
        this.zprava = zprava;
        this.zpravaNeskodna = zpravaNeskodna;
    }

    public String getAktivace() { return aktivace; }
    public String getCil() { return cil; }
    public String getZprava() { return zprava; }

    public String getZpravaNeskodna() {
        if (zpravaNeskodna.isEmpty()) return "Nic se nestalo.";
        return zpravaNeskodna;
    }

    // Podminka: prazdna = vzdy, PROUD = jen pri zapnutem proudu, jinak nazev lokality, kde musi hrac byt.
    public boolean muzeSeSpustit(HerniStav stav) {
        if (podminka.isEmpty()) return true;
        if (podminka.equals("PROUD")) return stav.isProudZapnuty();
        return stav.getHrac().getPozice().name().equals(podminka);
    }
}
