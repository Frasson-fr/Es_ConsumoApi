import org.example.API;
import org.example.Database;
import org.example.Pokemon;

import static java.lang.IO.println;
import static java.lang.IO.readln;
import java.io.IOException;

void main() throws InterruptedException {
    API api = new API();
    Database db = new Database();

    while (true) {
        String input = readln("Inserire nome o ID Pokemon (o 'esci' per terminare): ");
        if (input.equalsIgnoreCase("esci")) break;
        String cleanedInput = input.trim().toLowerCase();

        //1. cerca nel database locale
        Pokemon pokemon = db.findPokemon(input);

        if (pokemon != null) {
            println("[Trovato nel Database Locale!]");
            println(pokemon.toString());
        } else {
            //2. se non c'è, chiama l'API remota
            try {
                println("[Non presente nel Database, chiamata a PokéAPI in corso...]");
                pokemon = api.getPokemonByName(input.toLowerCase());

                //3. salva nel database per le future ricerche
                db.savePokemon(pokemon);

                println(pokemon.toString());
            } catch (IOException | InterruptedException e) {
                System.err.println("Errore: " + e.getMessage());
                Thread.sleep(50);
            }
        }
    }
}