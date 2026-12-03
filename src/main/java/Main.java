import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {
        try {
            HerniSvet hra = new HerniSvet();
            hra.spust();
        } catch (FileNotFoundException e) {
            System.out.println("Nepodařilo se nacist soubor lokality.txt.");
        }
    }
}
