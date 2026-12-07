package majak;

public class Ukol {
    private final String nazev;
    private String stav = "NEZNAMY";

    public Ukol(String nazev) { this.nazev = nazev; }
    public String getNazev() { return nazev; }
    public String getStav() { return stav; }
    public void setStav(String stav) { this.stav = stav; }
}
