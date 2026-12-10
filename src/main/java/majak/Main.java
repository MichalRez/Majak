package majak;

import java.io.FileNotFoundException;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            HerniSvet hra = new HerniSvet();
            hra.spust();
        } catch (FileNotFoundException e) {
            System.out.println("Nepodarilo se nacist soubor lokality.txt.");
        } catch (IOException e) {
            System.out.println("Nepodarilo se nacist herni data: " + e.getMessage());
        }
    }
}
