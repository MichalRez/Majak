package majak;

public class Strazce {
    public String promluv(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.DOMEK) {
            return "Strážce zde není, zkus domek strážce.";
        }
        Ukol ukol = stav.getUkolStrazce();
        if (ukol.getStav().equals("SPLNENY")) {
            return "Strážce: Děkuji za deník, hned kontaktuji pevninu. \nKlíčem, který jsi ode mě dostal, odemkneš dveře v dílně. Nejspíš bude problém ve strojovně za dílnou.";
        }
        if (ukol.getStav().equals("NEZNAMY")) {
            ukol.aktivuj();
            return "Strážce: Konečně jsi tady, potřebuji pomoct nahodit elektřinu, každou chvílí by totiž měla jedna z obchodních lodí proplouvat kolem ostrova a bez elektřiny nás neuvidí. \nNejdřív mi ale musíš přinést můj deník, mám v něm číslo na pevninu a měl bych jim co nejdřív nahlásit problém.";
        }
        if (stav.getHrac().maPredmet("denik")) {
            return "Strážce: Našel jsi můj deník, výborně! Rychle mi ho dej. (pouzij denik strazce)";
        }
        return "Strážce: Bez deníku se neposuneme. Musíš ho rychle najít. Mám pocit, že bude někde ve skladu.";
    }

    public String prijmiDenik(HerniStav stav) {
        if (stav.getHrac().getPozice() != TypLokality.DOMEK) {
            return "Strážce zde není, zkus domek strážce.";
        }
        if (stav.getUkolStrazce().getStav().equals("SPLNENY")) {
            return "Deník jsi už předal.";
        }
        if (!stav.getHrac().maPredmet("denik")) {
            return "Tento předmět zatím nemáš.";
        }
        Predmet klic = stav.najdiPredmet("klic");
        if (klic == null || !klic.getUmisteni().equals("NEZISKANY")) {
            return "Klíč není dostupný.";
        }
        stav.getHrac().odeber("denik");
        stav.getHrac().pridejPredmet(klic);
        stav.getUkolStrazce().spln();
        return "Vrátil jsi deník a získal jsi klíč od dveří v dílně, teď rychle zjistit, proč nejede elektřina.";
    }
}
