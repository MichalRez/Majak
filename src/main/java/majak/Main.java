package majak;

import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {
        try {
            HerniSvet hra = new HerniSvet();
            hra.spust();
        } catch (FileNotFoundException e) {
            System.out.println("Nepodarilo se nacist soubor lokality.txt.");
        }
    }
}
