package majak;

public class NebezpecnyPredmet extends Predmet {
    public NebezpecnyPredmet(String id, String nazev, String popis, String umisteni,
                             String aktivace, String zprava) {
        super(id, nazev, popis, umisteni);
    }
    public String getAktivace() { return ""; }
    public String getZprava() { return ""; }
}
