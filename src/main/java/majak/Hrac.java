package majak;

import java.util.ArrayList;

public class Hrac {

    private TypLokality pozice = TypLokality.PRISTAV;
    private final ArrayList<Predmet> inventar = new ArrayList<>();

    public TypLokality getPozice() {
        return pozice;
    }

    public void setPozice(TypLokality pozice) {
        if (pozice == null) throw new IllegalArgumentException("Neplatna pozice.");
        this.pozice = pozice;
    }

    public ArrayList<Predmet> getInventar() {
        return new ArrayList<>(inventar);
    }

    // Stream API: zjisteni, jestli ma hrac predmet s danym nazvem.
    public boolean maPredmet(String id) {
        return inventar.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id));
    }

    public boolean vezmi(Predmet predmet) {
        if (predmet == null || !predmet.jeVMistnosti(pozice) || maPredmet(predmet.getId())) {
            return false;
        }
        pridejPredmet(predmet);
        return true;
    }

    public boolean poloz(String id) {
        Predmet predmet = najdiVInventari(id);
        if (predmet == null) return false;
        inventar.remove(predmet);
        predmet.setUmisteni(pozice.name());
        return true;
    }

    public boolean odeber(String id) {
        Predmet predmet = najdiVInventari(id);
        if (predmet == null) return false;
        inventar.remove(predmet);
        predmet.setUmisteni("SPOTREBOVANO");
        return true;
    }

    public void pridejPredmet(Predmet predmet) {
        if (predmet == null || maPredmet(predmet.getId())) return;
        predmet.setUmisteni("INVENTAR");
        inventar.add(predmet);
    }

    private Predmet najdiVInventari(String id) {
        return inventar.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
    }
}