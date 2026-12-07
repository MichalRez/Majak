package majak;

import java.util.ArrayList;

public class Hrac {
    private TypLokality pozice = TypLokality.PRISTAV;
    private final ArrayList<Predmet> inventar = new ArrayList<>();

    public TypLokality getPozice() { return pozice; }
    public void setPozice(TypLokality pozice) { this.pozice = pozice; }
    public ArrayList<Predmet> getInventar() { return new ArrayList<>(inventar); }
    public boolean maPredmet(String id) { return false; }
    public boolean vezmi(Predmet predmet) { return false; }
    public boolean poloz(String id) { return false; }
    public boolean odeber(String id) { return false; }
    public void pridejPredmet(Predmet predmet) { }
}
