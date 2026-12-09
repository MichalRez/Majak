package majak;

public class NebezpecnyPredmet extends Predmet {
    private final String aktivace;
    private final String zprava;

    public NebezpecnyPredmet(String id, String nazev, String popis, String umisteni, String aktivace, String zprava) {
        super(id, nazev, popis, umisteni);
        this.aktivace = aktivace;
        this.zprava = zprava;
    }
    public String getAktivace() {
        return aktivace;
    }
    public String getZprava() {
        return zprava;
    }
}
