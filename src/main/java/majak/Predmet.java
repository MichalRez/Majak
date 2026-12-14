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
        setUmisteni(umisteni);
    }

    public String getId() {
        return id;
    }
    public String getNazev() {
        return nazev;
    }
    public String getPopis() {
        return popis;
    }
    public String getUmisteni() {
        return umisteni;
    }

    public void setUmisteni(String umisteni) {
        if (umisteni == null || umisteni.isBlank()) {
            throw new IllegalArgumentException("Předmět musí mít umístění.");
        }
        if (!umisteni.equals("INVENTAR") && !umisteni.equals("SPOTREBOVANO")
                && !umisteni.equals("NEZISKANY")) {
            TypLokality.valueOf(umisteni);
        }
        this.umisteni = umisteni;
    }

    public boolean jeVMistnosti(TypLokality mistnost) {
        return umisteni.equals(mistnost.name());
    }
}