package majak;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            HerniSvet hra = new HerniSvet();
            hra.spust();
        } catch (IOException e) {
            System.out.println("Nepodařilo se načíst herní data: " + e.getMessage());
        }
    }
}
