package majak;

public class Ukol {
    private final String nazev;
    private String stav = "NEZNAMY";

    public Ukol(String nazev) { this.nazev = nazev; }
    public String getNazev() { return nazev; }
    public String getStav() { return stav; }

    public void setStav(String stav) {
        if (!stav.equals("NEZNAMY") && !stav.equals("AKTIVNI") && !stav.equals("SPLNENY")) {
            throw new IllegalArgumentException("Neznamy stav ukolu: " + stav);
        }
        this.stav = stav;
    }

    public void aktivuj() {
        if (stav.equals("NEZNAMY")) stav = "AKTIVNI";
    }

    public void spln() { stav = "SPLNENY"; }
}
