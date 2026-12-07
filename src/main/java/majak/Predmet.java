package majak;

public class Predmet {
    private final String id;
    private final String nazev;
    private final String popis;
    private String umisteni;

    public Predmet(String id, String nazev, String popis, String umisteni) {
        this.id = id;
        this.nazev = nazev;
        this.popis = popis;
        this.umisteni = umisteni;
    }

    public String getId() { return id; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }
    public String getUmisteni() { return umisteni; }
    public void setUmisteni(String umisteni) { this.umisteni = umisteni; }
}
